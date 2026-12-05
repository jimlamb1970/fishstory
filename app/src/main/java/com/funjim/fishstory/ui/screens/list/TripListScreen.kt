package com.funjim.fishstory.ui.screens.list

import com.funjim.fishstory.ui.dialogs.DeleteDialog
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.TripSummary
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.CategoryType
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.SortChip
import com.funjim.fishstory.ui.cards.TripAction
import com.funjim.fishstory.ui.cards.TripCardWithMenu
import com.funjim.fishstory.ui.utils.VerticalScrollToItemBar
import com.funjim.fishstory.ui.utils.createPublicImageUri
import com.funjim.fishstory.ui.utils.getOnChipColor
import com.funjim.fishstory.ui.utils.rememberLocationPickerState
import com.funjim.fishstory.viewmodels.TripListFilter
import com.funjim.fishstory.viewmodels.TripListViewModel
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import com.funjim.fishstory.ui.utils.getChipColor
import com.funjim.fishstory.viewmodels.TripSortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripListScreen(
    viewModel: TripListViewModel,
    navigateToTripDetails: (String, CategoryType) -> Unit,
    navigateToFishList: (String, Boolean) -> Unit,
    navigateToAddTrip: () -> Unit,
    navigateBack: () -> Unit
) {
    val hasLocationPermission by viewModel.hasLocationPermission.collectAsStateWithLifecycle()

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val currentOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val reversed by viewModel.isReversed.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var tripToDelete by remember { mutableStateOf<TripSummary?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val filter by viewModel.tripFilter.collectAsStateWithLifecycle()

    // State to keep track of which trip we are currently modifying
    var selectedTrip by remember { mutableStateOf<TripSummary?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    val deviceLocation by viewModel.deviceLocation.collectAsStateWithLifecycle()
    val locationPicker = rememberLocationPickerState(
        deviceLocation = deviceLocation?.let { it.latitude to it.longitude },
        existingLat = selectedTrip?.trip?.latitude,
        existingLng = selectedTrip?.trip?.longitude,
        onFetchLocation = { scope.launch { viewModel.fetchDeviceLocationOnce() } },
        onLocationConfirmed = { lat, lng ->
            selectedTrip?.let { summary ->
                viewModel.saveTrip(summary.trip.copy(latitude = lat, longitude = lng))
            }
        }
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                    // This can happen if the provider doesn't support persistable permissions
                }
                selectedTrip?.let { trip ->
                    viewModel.addTripPhoto(
                        tripId = trip.trip.id,
                        uri = uri
                    )
                }
            }
        }
    )

    var tempUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                tempUri?.let {
                    selectedTrip?.let { trip ->
                        viewModel.addTripPhoto(
                            tripId = trip.trip.id,
                            uri = it
                        )
                    }
                }
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val uri = createPublicImageUri(context)
            tempUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    val onAction: (TripAction) -> Unit = { action ->
        when (action) {
            is TripAction.View -> {}
            is TripAction.Menu -> {
                showMenu = true
                selectedTrip = action.tripSummary
            }
            is TripAction.OpenMap -> {
                val mapUri =
                    "https://www.google.com/maps/search/?api=1&query=${action.lat},${action.lng}".toUri()
                val intent = Intent(Intent.ACTION_VIEW, mapUri)
                try {
                    context.startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        "Could not open map",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            is TripAction.UseCurrentLocation -> {
                showMenu = false
                scope.launch {
                    val location = viewModel.fetchLocation()
                    if (location != null) {
                        viewModel.saveTrip(
                            action.tripSummary.trip.copy(
                                latitude = location.latitude,
                                longitude = location.longitude
                            )
                        )
                        Toast.makeText(
                            context,
                            "Location updated",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Could not get location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            is TripAction.SelectLocation -> {
                showMenu = false
                locationPicker.openPicker()
            }
            is TripAction.ClearLocation -> {
                showMenu = false
                scope.launch {
                    viewModel.saveTrip(
                        action.tripSummary.trip.copy(latitude = null, longitude = null)
                    )
                    Toast.makeText(context, "Location cleared", Toast.LENGTH_SHORT)
                        .show()
                }
            }
            is TripAction.SelectPhoto -> {
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            is TripAction.TakePhoto -> {
                val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                    val uri = createPublicImageUri(context)
                    tempUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
            is TripAction.Delete -> {
                showMenu = false
                tripToDelete = action.tripSummary
                showDeleteDialog = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Trips")
                        val total = state.liveTrips.size +
                                state.upcomingTrips.size +
                                state.completedTrips.size
                        BadgeCount(
                            count = total,
                            badgeColor = MaterialTheme.colorScheme.onPrimary,
                            textColor = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { navigateToAddTrip() }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                AppIcons.Default.Boat,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp))

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp, y = 4.dp) // Adjust offset to position on the edge
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Trip",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())) {
                    SortChip(
                        "Upcoming",
                        count = state.upcomingTrips.size,
                        selected = (filter == TripListFilter.UPCOMING),
                        onClick =  {
                            viewModel.updateTripFilter(TripListFilter.UPCOMING)

                        }
                    )
                    SortChip(
                        "Live",
                        count = state.liveTrips.size,
                        selected = (filter == TripListFilter.LIVE),
                        onClick = {
                            viewModel.updateTripFilter(TripListFilter.LIVE)
                        }
                    )
                    SortChip(
                        "Completed",
                        count = state.completedTrips.size,
                        selected = (filter == TripListFilter.COMPLETED),
                        onClick = {
                            viewModel.updateTripFilter(TripListFilter.COMPLETED)
                        }
                    )
                }

                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter Trips",
                    tint = getOnChipColor()
                )
            }

            if (filter == TripListFilter.COMPLETED) {
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            SortChip(
                                "Name",
                                currentOrder == TripSortOrder.NAME,
                                onClick = {
                                    viewModel.setSortOrder(TripSortOrder.NAME)
                                }
                            )
                            SortChip(
                                "Date",
                                currentOrder == TripSortOrder.DATE,
                                onClick = {
                                    viewModel.setSortOrder(TripSortOrder.DATE)
                                }
                            )
                            SortChip(
                                "Fish Caught",
                                currentOrder == TripSortOrder.FISH_CAUGHT,
                                onClick = {
                                    viewModel.setSortOrder(TripSortOrder.FISH_CAUGHT)
                                }
                            )
                        }

                        Spacer(Modifier.width(4.dp))

                        IconButton(
                            onClick = { viewModel.toggleReverse() },
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = getChipColor(),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .size(34.dp)
                        ) {
                            Icon(
                                imageVector =
                                    if (reversed) Icons.Default.ArrowUpward
                                    else Icons.Default.ArrowDownward,
                                contentDescription = "Reverse Sort",
                                tint = getOnChipColor(),
                            )
                        }
                    }
                }
            }

            val listState = rememberLazyListState()

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(state = listState, modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    when (filter) {
                        TripListFilter.UPCOMING -> {
                            itemsIndexed(state.upcomingTrips) { index, trip ->
                                TripCardWithMenu(
                                    tripSummary = trip,
                                    verbose = appSettings.display.verboseCards,
                                    index = index,
                                    totalItems = state.upcomingTrips.size,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    hasLocationPermission,
                                    thumbnailFlow = viewModel.tripThumbnail(trip.trip.id),
                                    photosFlow = viewModel.tripPhotos(trip.trip.id),
                                    onNavigateToDetails = navigateToTripDetails,
                                    onEventClick = {
                                        navigateToTripDetails(trip.trip.id, CategoryType.EVENTS)
                                    },
                                    onFishClick = { tripId, _, targetOnly ->
                                        navigateToFishList(tripId, targetOnly)
                                    },
                                    onFishermanClick = {
                                        navigateToTripDetails(trip.trip.id, CategoryType.FISHERMEN)
                                    },
                                    onPhotoAdded = { viewModel.addTripPhoto(trip.trip.id, it) },
                                    onPhotoTaken = { viewModel.addTripPhoto(trip.trip.id, it) },
                                    onSetThumbnail = { photo -> viewModel.setTripThumbnail(photo) },
                                    onPhotoDeleted = { photo -> viewModel.deleteTripPhoto(photo) },
                                    onAction = onAction,
                                    showMenu = showMenu && selectedTrip?.trip?.id == trip.trip.id,
                                    onMenuDismiss = { showMenu = false }
                                )
                            }
                        }

                        TripListFilter.LIVE -> {
                            itemsIndexed(state.liveTrips) { index, trip ->
                                TripCardWithMenu(
                                    tripSummary = trip,
                                    verbose = appSettings.display.verboseCards,
                                    index = index,
                                    totalItems = state.liveTrips.size,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    hasLocationPermission,
                                    thumbnailFlow = viewModel.tripThumbnail(trip.trip.id),
                                    photosFlow = viewModel.tripPhotos(trip.trip.id),
                                    onNavigateToDetails = navigateToTripDetails,
                                    onEventClick = {
                                        navigateToTripDetails(trip.trip.id, CategoryType.EVENTS)
                                    },
                                    onFishClick = { tripId, _, targetOnly ->
                                        navigateToFishList(tripId, targetOnly)
                                    },
                                    onFishermanClick = {
                                        navigateToTripDetails(trip.trip.id, CategoryType.FISHERMEN)
                                    },
                                    onPhotoAdded = { viewModel.addTripPhoto(trip.trip.id, it) },
                                    onPhotoTaken = { viewModel.addTripPhoto(trip.trip.id, it) },
                                    onSetThumbnail = { photo -> viewModel.setTripThumbnail(photo) },
                                    onPhotoDeleted = { photo -> viewModel.deleteTripPhoto(photo) },
                                    onAction = onAction,
                                    showMenu = showMenu && selectedTrip?.trip?.id == trip.trip.id,
                                    onMenuDismiss = { showMenu = false }
                                )
                            }
                        }

                        TripListFilter.COMPLETED -> {
                            itemsIndexed(state.completedTrips) { index, trip ->
                                TripCardWithMenu(
                                    tripSummary = trip,
                                    verbose = appSettings.display.verboseCards,
                                    index = index,
                                    totalItems = state.completedTrips.size,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    hasLocationPermission,
                                    thumbnailFlow = viewModel.tripThumbnail(trip.trip.id),
                                    photosFlow = viewModel.tripPhotos(trip.trip.id),
                                    onNavigateToDetails = navigateToTripDetails,
                                    onEventClick = {
                                        navigateToTripDetails(trip.trip.id, CategoryType.EVENTS)
                                    },
                                    onFishClick = { tripId, _, targetOnly ->
                                        navigateToFishList(tripId, targetOnly)
                                    },
                                    onFishermanClick = {
                                        navigateToTripDetails(trip.trip.id, CategoryType.FISHERMEN)
                                    },
                                    onPhotoAdded = { viewModel.addTripPhoto(trip.trip.id, it) },
                                    onPhotoTaken = { viewModel.addTripPhoto(trip.trip.id, it) },
                                    onSetThumbnail = { photo -> viewModel.setTripThumbnail(photo) },
                                    onPhotoDeleted = { photo -> viewModel.deleteTripPhoto(photo) },
                                    onAction = onAction,
                                    showMenu = showMenu && selectedTrip?.trip?.id == trip.trip.id,
                                    onMenuDismiss = { showMenu = false }
                                )
                            }
                        }
                    }
                }

                VerticalScrollToItemBar(
                    state = listState,
                    imageVector = AppIcons.Default.Boat,
                    onToggleAlignment = {
                        viewModel.updateScrollbarOnLeft()
                    },
                    modifier = Modifier
                        .align(if (appSettings.display.scrollbarOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 4.dp, horizontal = 0.dp)
                )
            }
        }
    }

    // DELETE CONFIRMATION
    if (showDeleteDialog) {
        tripToDelete?.let { item ->
            DeleteDialog(
                title = "Delete Trip",
                message = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if ((item.fishCaught > 0) || (item.eventCount > 0)) {
                            Text("There ${if (item.fishCaught == 1) "is" else "are"} currently ${item.fishCaught} fish associated with this trip.")
                            Text("There ${if (item.eventCount == 1) "is" else "are"} currently ${item.eventCount} ${if (item.eventCount == 1) "event" else "events"} associated with this trip")
                            Text("Deleting this trip will delete all fish and events associated with it.")
                            Text("Are you sure you want to proceed?")
                        } else {
                            Text("Are you sure you want to delete this trip?")
                            Text("No fish or events are currently associated with this trip.")
                        }
                    }
                },
                onConfirm = {
                    viewModel.deleteTrip(item.trip)
                    showDeleteDialog = !showDeleteDialog
                },
                onDismiss = { showDeleteDialog = !showDeleteDialog }
            )
        }
    }
}
