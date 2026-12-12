package com.funjim.fishstory.ui.screens

import com.funjim.fishstory.ui.dialogs.DeleteDialog
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.EventDetailedSummary
import com.funjim.fishstory.model.EventSummary
import com.funjim.fishstory.model.SkyCondition
import com.funjim.fishstory.model.Trip
import com.funjim.fishstory.model.TripDetailedSummary
import com.funjim.fishstory.model.TripSummary
import com.funjim.fishstory.model.Water
import com.funjim.fishstory.model.WaterClarity
import com.funjim.fishstory.model.Weather
import com.funjim.fishstory.ui.cards.TripAction
import com.funjim.fishstory.viewmodels.DashboardViewModel
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.AchievementItem
import com.funjim.fishstory.ui.utils.FishListRoute
import com.funjim.fishstory.ui.utils.StatItem
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.cards.TripCardWithMenu
import com.funjim.fishstory.ui.utils.createPublicImageUri
import com.funjim.fishstory.ui.utils.getCardBorderColor
import com.funjim.fishstory.ui.utils.getCardColor
import com.funjim.fishstory.ui.utils.getOnCardColor
import com.funjim.fishstory.ui.utils.getOnCardSecondaryColor
import com.funjim.fishstory.ui.utils.rememberLocationPickerState
import com.funjim.fishstory.ui.utils.toLengthDisplayString
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalLocale
import com.funjim.fishstory.model.LimitSummary
import com.funjim.fishstory.ui.utils.CategoryType
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.StatusGumball
import com.funjim.fishstory.ui.crud.NewSkyConditionDialog
import com.funjim.fishstory.ui.crud.NewWaterClarityDialog
import com.funjim.fishstory.ui.crud.WaterDialog
import com.funjim.fishstory.ui.crud.WeatherDialog
import com.funjim.fishstory.ui.utils.GumballStatus
import com.funjim.fishstory.ui.utils.getMainButtonColor
import com.funjim.fishstory.ui.utils.getOnMainButtonColor
import com.funjim.fishstory.ui.utils.rememberGumballStatus
import androidx.core.net.toUri

private data class GridParams(
    val text: String,
    val icon: ImageVector,
    val iconOverlay: ImageVector? = null,
    val iconOverride: Boolean = false,
    val count: Int = 0,
    val onClink: () -> Unit
)

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    onFishListNavigate: (FishListRoute) -> Unit,
    viewModel: DashboardViewModel
) {
    val hasLocationPermission by viewModel.hasLocationPermission.collectAsStateWithLifecycle()

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeTripEvents by viewModel.activeTripEvents.collectAsStateWithLifecycle()

    // State to keep track of which trip we are currently modifying
    var showTripToDeleteDialog by remember { mutableStateOf(false) }
    var tripToDelete by remember { mutableStateOf<TripSummary?>(null) }
    var selectedTrip by remember { mutableStateOf<TripSummary?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    val limitSummaries by viewModel.limitSummaries.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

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
                showTripToDeleteDialog = true
            }
        }
    }

    // Scaffold automatically calculates the "Safe Area" for the Top Bar and Bottom Bar
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding), // Apply the safe padding here!
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                if (state.activeTrips.isNotEmpty() && activeTripEvents.active.isNotEmpty()) {
                    ActiveTripCard(
                        viewModel = viewModel,
                        activeTrips = state.activeTrips,
                        activeEvents = activeTripEvents.active,
                        limitSummaries = limitSummaries,
                        eventSummary = state.eventSummary,
                        tripSummary = state.tripSummary,
                        useImperial = appSettings.display.useImperialUnits,
                        onToggleImperialUnits = { viewModel.toggleImperialUnits() },
                        onTripClick = { tripId -> onNavigate("trip_details/$tripId") },
                        onEventClick = { tripId, eventId -> onNavigate("event_details/$eventId/$tripId") },
                        onLimitClick = { tripId, eventId -> onNavigate("event_details/$eventId/$tripId?category=${CategoryType.LIMITS}") },
                        onClick = { tripId, eventId -> onNavigate("event_details/$eventId/$tripId") },
                        onFishClick = { tripId, eventId, targetOnly ->
                            onFishListNavigate(FishListRoute(
                                tripId = tripId,
                                eventId = eventId,
                                targetOnly = targetOnly))
                        },
                        onSwipe = { tripId, eventId -> viewModel.selectEvent(tripId, eventId) },
                        onLogFish = { tripId, eventId -> onNavigate("add_fish/$tripId/$eventId") }
                    )
                } else {
                    // Empty state leads user to create new trip
                    NewTripHeroCard(onCreateClick = { onNavigate("add_trip") })
                }
                HorizontalDivider(
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.primary // Michigan Blue
                )
            }

            // 2. UPCOMING TRIPS (Horizontal Row)
            if ((activeTripEvents.upcoming.isNotEmpty() || state.upcomingTrips.isNotEmpty())) {
                item {
                    Text("Upcoming Adventures", style = MaterialTheme.typography.titleLarge)

                    if (activeTripEvents.upcoming.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        ) {
                            Text("Upcoming Events", style = MaterialTheme.typography.titleSmall)
                            if (activeTripEvents.upcoming.size > 1) {
                                BadgeCount(
                                    count = activeTripEvents.upcoming.size,
                                    badgeColor = getMainButtonColor(),
                                    textColor = getOnMainButtonColor()
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(activeTripEvents.upcoming) { upcomingEvent ->
                                UpcomingEventChip(
                                    tripName = upcomingEvent.trip.name,
                                    eventName = upcomingEvent.event.name,
                                    eventTime = upcomingEvent.event.startTime,
                                    onEventClick = { onNavigate("event_details/${upcomingEvent.event.id}/${upcomingEvent.trip.id}") }
                                )
                            }
                        }
                    }

                    if (state.upcomingTrips.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        ) {
                            Text("Upcoming Trips", style = MaterialTheme.typography.titleSmall)
                            if (state.upcomingTrips.size > 1) {
                                BadgeCount(
                                    count = state.upcomingTrips.size,
                                    badgeColor = getMainButtonColor(),
                                    textColor = getOnMainButtonColor()
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.upcomingTrips) { trip ->
                                UpcomingTripChip(
                                    trip = trip,
                                    onTripClick = { onNavigate("trip_details/$it") }
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 3. NAVIGATION GRID (The "Get to Everything" section)
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.toggleShowAllCategories() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector =
                                if (appSettings.display.showAllCategories) Icons.Default.ExpandLess
                                else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }
                    Text("Management", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(4.dp))
                DashboardGrid(
                    showAll = appSettings.display.showAllCategories,
                    onBaitsClick = { onNavigate("manage_baits") },
                    onBodiesOfWaterClick = { onNavigate("manage_bodies_of_water") },
                    onFishClick = { onNavigate("fish") },
                    onFishermenClick = { onNavigate("fishermen") },
                    onFishingMethodsClick = { onNavigate("manage_fishing_methods") },
                    onLuresClick = { onNavigate("lures") },
                    onLimitsClick = { onNavigate("manage_limits") },
                    onSettingsClick = { onNavigate("settings") },
                    onSkyConditionsClick = { onNavigate("manage_sky_conditions") },
                    onSpeciesClick = { onNavigate("manage_species") },
                    onTripsClick = { onNavigate("trips") },
                    onWaterClarityClick = { onNavigate("manage_water_clarity") }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.primary // Michigan Blue
                )
            }

            // 4. PREVIOUS TRIPS
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent History", style = MaterialTheme.typography.titleLarge)
                    if (state.recentTrips.size > 1) {
                        BadgeCount(
                            count = state.recentTrips.size,
                            badgeColor = getMainButtonColor(),
                            textColor = getOnMainButtonColor()
                        )
                    }
                }
            }

            val totalItems = state.recentTrips.size
            itemsIndexed(state.recentTrips) { index, trip ->
                TripCardWithMenu(
                    tripSummary = trip,
                    verbose = appSettings.display.verboseCards,
                    index = index,
                    totalItems = totalItems,
                    modifier = Modifier.padding(),
                    hasLocationPermission,
                    thumbnailFlow = viewModel.tripThumbnail(trip.trip.id),
                    photosFlow = viewModel.tripPhotos(trip.trip.id),
                    onNavigateToDetails = { tripId, categoryType ->
                        onNavigate("trip_details/${tripId}?category=${categoryType.name}")
                    },
                    onThumbnailLongClick = {
                        viewModel.toggleVerboseCards()
                    },
                    onEventClick = {
                        val category = CategoryType.EVENTS
                        onNavigate("trip_details/${trip.trip.id}?category=${category.name}")
                    },
                    onFishClick = { tripId, _, targetOnly ->
                        onFishListNavigate(FishListRoute(
                            tripId = tripId,
                            targetOnly = targetOnly))
                    },
                    onFishermanClick = {
                        val category = CategoryType.FISHERMEN
                        onNavigate("trip_details/${trip.trip.id}?category=${category.name}")
                    },
                    onPhotoAdded = { viewModel.addTripPhoto(trip.trip.id, it) },
                    onPhotoTaken = { viewModel.addTripPhoto(trip.trip.id, it) },
                    onSetThumbnail = { photo -> viewModel.setTripThumbnail(photo) },
                    onPhotoDeleted = { photo -> viewModel.deleteTripPhoto(photo) },
                    onAction = onAction,
                    showMenu = showMenu && selectedTrip?.trip?.id == trip.trip.id,
                    onMenuDismiss = { showMenu = false }
                )
                //TripHistoryRow(trip)
            }
        }
    }
    // DELETE CONFIRMATION
    if (showTripToDeleteDialog) {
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
                    showTripToDeleteDialog = !showTripToDeleteDialog
                },
                onDismiss = { showTripToDeleteDialog = !showTripToDeleteDialog }
            )
        }
    }
}

@Composable
fun ActiveTripCard(
    viewModel: DashboardViewModel,
    activeTrips: List<TripSummary>,
    activeEvents: List<EventSummary>,
    limitSummaries: List<LimitSummary>,
    eventSummary: EventDetailedSummary?,
    tripSummary: TripDetailedSummary?,
    useImperial: Boolean,
    onToggleImperialUnits: () -> Unit,
    onClick: (String, String) -> Unit,
    onTripClick: (String) -> Unit,
    onEventClick: (String, String) -> Unit,
    onLimitClick: (String, String) -> Unit,
    onFishClick: (String?, String?, Boolean) -> Unit,
    onSwipe: (String, String) -> Unit,
    onLogFish: (String, String) -> Unit
) {
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    var currentIndex by remember { mutableIntStateOf(0) }
    var tripExpanded by remember { mutableStateOf(false) }
    val currentEvent = activeEvents.getOrNull(currentIndex) ?: return
    val trip = activeTrips.find { it.trip.id == currentEvent.event.tripId } ?: return

    val limitExceedCount = limitSummaries.sumOf { it.limitExceededCount }
    val limitReachedCount = limitSummaries.sumOf { it.limitReachedCount }
    val limitCount = limitSummaries.sumOf { it.limitCount }

    val gumballStatus = rememberGumballStatus(
        limitExceededCount = limitExceedCount,
        limitReachedCount = limitReachedCount,
        limitCount = limitCount
    )

    val hasLimits = limitSummaries.isNotEmpty()

    val allWaterClarity by viewModel.allWaterClarity.collectAsStateWithLifecycle()
    var showAddWaterDialog by remember { mutableStateOf(false) }
    var showAddWaterClarityDialog by remember { mutableStateOf(false) }

    val allSkyConditions by viewModel.allSkyConditions.collectAsStateWithLifecycle()
    var showAddWeatherDialog by remember { mutableStateOf(false) }
    var showAddSkyConditionDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(currentEvent.event.tripId, currentEvent.event.id) }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .pointerInput(activeEvents.size) {
                var dragTotal = 0f
                detectHorizontalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onDragEnd = {
                        when {
                            dragTotal < -50f && currentIndex < activeEvents.size - 1 -> {
                                currentIndex++
                                tripExpanded = false
                                onSwipe(
                                    activeEvents[currentIndex].event.tripId,
                                    activeEvents[currentIndex].event.id)
                            }
                            dragTotal > 50f && currentIndex > 0 -> {
                                currentIndex--
                                tripExpanded = false
                                onSwipe(
                                    activeEvents[currentIndex].event.tripId,
                                    activeEvents[currentIndex].event.id)
                            }
                        }
                        dragTotal = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragTotal += dragAmount
                    }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasLimits) {
                        StatusGumball(
                            status = gumballStatus,
                            size = 28.dp,
                            borderWidth = 2.dp,
                            borderColor = MaterialTheme.colorScheme.onTertiary,
                            onClick = {
                                onLimitClick(
                                    activeEvents[currentIndex].event.tripId,
                                    activeEvents[currentIndex].event.id
                                )
                            }
                        )
                    } else {
                        Icon(
                            AppIcons.Default.CanoeEmpty,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("LIVE EVENT", style = MaterialTheme.typography.labelLarge)
                }
                if (activeEvents.size > 1) {
                    Text(
                        text = "${currentIndex + 1} / ${activeEvents.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f)
                    )
                }
            }

            CenteredRowText(
                trip.trip.name,
                prefixText = "Trip",
                onClick = { onTripClick(trip.trip.id) },
                icon = if (trip.fishCaught != currentEvent.fishCaught)
                    if (tripExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore
                    else null,
                onIconClick = { tripExpanded = !tripExpanded }
            )

            AnimatedVisibility(
                visible = tripExpanded,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
            ) {
                if (trip.fishCaught != currentEvent.fishCaught) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatItem(
                                label = "CAUGHT",
                                value = "${trip.fishCaught}",
                                color = MaterialTheme.colorScheme.onTertiary,
                                labelColor = MaterialTheme.colorScheme.onTertiary
                            )

                            IconButton(
                                onClick = { onFishClick(currentEvent.event.tripId, null, false) }
                            ) {
                                Icon(
                                    imageVector = AppIcons.Default.LeapingFishWithFins,
                                    contentDescription = "Fish",
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onTertiary
                                )
                            }

                            StatItem(
                                label = "KEPT",
                                value = "${trip.fishKept}",
                                color = MaterialTheme.colorScheme.onTertiary,
                                labelColor = MaterialTheme.colorScheme.onTertiary
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 0.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.onTertiary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatItem(
                                label = "CAUGHT",
                                value = "${trip.targetFishCaught}",
                                color = MaterialTheme.colorScheme.onTertiary,
                                labelColor = MaterialTheme.colorScheme.onTertiary
                            )

                            IconButton(
                                onClick = { onFishClick(currentEvent.event.tripId, null, true) }
                            ) {
                                Icon(
                                    imageVector = AppIcons.Default.TargetFish,
                                    contentDescription = "Fish",
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onTertiary
                                )
                            }

                            StatItem(
                                label = "KEPT",
                                value = "${trip.targetFishKept}",
                                color = MaterialTheme.colorScheme.onTertiary,
                                labelColor = MaterialTheme.colorScheme.onTertiary
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 0.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.onTertiary
                        )

                        tripSummary?.let { trip ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AchievementItem(
                                    icon = Icons.Default.Person,
                                    label = "Most Caught",
                                    name = trip.mostCaughtFisherman,
                                    description =
                                        if (trip.mostCaught == null) ""
                                        else "(${trip.mostCaught} fish)",
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    labelColor = MaterialTheme.colorScheme.onTertiary
                                )
                                AchievementItem(
                                    icon = Icons.Default.Person,
                                    label = "Biggest Fish",
                                    name = trip.bigFishFisherman,
                                    description =
                                        if (trip.bigFishLength == null) ""
                                        else "(${
                                            trip.bigFishLength.toLengthDisplayString(
                                                useImperial = useImperial,
                                                useFractions = true
                                            )
                                        } : ${trip.bigFishSpecies})",
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    labelColor = MaterialTheme.colorScheme.onTertiary
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }
                }
            }

            CenteredRowText(
                currentEvent.event.name,
                prefixText = "Event",
                onClick = { onEventClick(currentEvent.event.tripId, currentEvent.event.id) }
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(
                    label = "CAUGHT",
                    value = "${currentEvent.fishCaught}",
                    color = MaterialTheme.colorScheme.onTertiary,
                    labelColor = MaterialTheme.colorScheme.onTertiary)

                IconButton(
                    onClick = { onFishClick(currentEvent.event.tripId, currentEvent.event.id, false) }
                ) {
                    Icon(
                        imageVector = AppIcons.Default.LeapingFishWithFins,
                        contentDescription = "Fish",
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onTertiary
                    )
                }

                StatItem(
                    label = "KEPT",
                    value = "${currentEvent.fishKept}",
                    color = MaterialTheme.colorScheme.onTertiary,
                    labelColor = MaterialTheme.colorScheme.onTertiary)
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 0.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.onTertiary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(
                    label = "CAUGHT",
                    value = "${currentEvent.targetFishCaught}",
                    color = MaterialTheme.colorScheme.onTertiary,
                    labelColor = MaterialTheme.colorScheme.onTertiary
                )

                IconButton(
                    onClick = { onFishClick(currentEvent.event.tripId, currentEvent.event.id, true) }
                ) {
                    Icon(
                        imageVector = AppIcons.Default.TargetFish,
                        contentDescription = "Fish",
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onTertiary
                    )
                }

                StatItem(
                    label = "KEPT",
                    value = "${currentEvent.targetFishKept}",
                    color = MaterialTheme.colorScheme.onTertiary,
                    labelColor = MaterialTheme.colorScheme.onTertiary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                val hasAchievements = eventSummary != null &&
                        eventSummary.mostCaught != null &&
                        eventSummary.mostCaught != 0

                AnimatedVisibility(
                    visible = hasAchievements,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    if (eventSummary != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 0.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AchievementItem(
                                    icon = Icons.Default.Person,
                                    label = "Most Caught",
                                    name = eventSummary.mostCaughtFisherman,
                                    description = "(${eventSummary.mostCaught} fish)",
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    labelColor = MaterialTheme.colorScheme.onTertiary
                                )
                                AchievementItem(
                                    icon = Icons.Default.Person,
                                    label = "Biggest Fish",
                                    name = eventSummary.bigFishFisherman,
                                    description =
                                        if (eventSummary.bigFishLength == null) ""
                                        else "(${
                                            eventSummary.bigFishLength.toLengthDisplayString(
                                                useImperial = useImperial,
                                                useFractions = true
                                            )
                                        } : ${eventSummary.bigFishSpecies})",
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    labelColor = MaterialTheme.colorScheme.onTertiary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            ActiveTripGrid(
                waterCount = currentEvent.waterList.size,
                weatherCount = currentEvent.weatherList.size,
                onFishClick = { onLogFish(currentEvent.event.tripId, currentEvent.event.id) },
                onWaterClick = { showAddWaterDialog = true },
                onWeatherClick = { showAddWeatherDialog = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )

            if (activeEvents.size > 1) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    activeEvents.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (index == currentIndex) 8.dp else 6.dp)
                                .background(
                                    color = if (index == currentIndex)
                                        MaterialTheme.colorScheme.onSecondary
                                    else
                                        MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }

    if (showAddWaterDialog) {
        val sortedWaterList = remember(currentEvent.waterList) {
            currentEvent.waterList.sortedByDescending { it.water.timestamp }
        }

        WaterDialog(
            initialTemp = sortedWaterList.firstOrNull()?.water?.temperature,
            initialDepth = sortedWaterList.firstOrNull()?.water?.depth,
            initialClarity = sortedWaterList.firstOrNull()?.water?.clarityId,
            allClarity = allWaterClarity,
            pendingClarity = viewModel.pendingWaterClarityId,
            useImperial = useImperial,
            title = if (sortedWaterList.isEmpty()) { "Set Water Conditions" } else {"Update Water Conditions"} ,
            thumbnailProvider = { clarity ->
                val thumbnailFlow = remember(clarity.id) {
                    viewModel.waterClarityThumbnail(clarity.id)
                }
                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                ThumbnailBox(
                    thumbnail = thumbnail,
                    imageVector = AppIcons.Default.WaterSet,
                    modifier = Modifier.size(48.dp)
                )
            },
            onToggleImperialUnits = { onToggleImperialUnits() },
            onDismiss = { showAddWaterDialog = !showAddWaterDialog },
            onConfirm = { temp, depth, clarity ->
                val newWater = Water(
                    tripId = currentEvent.event.tripId,
                    eventId = currentEvent.event.id,
                    temperature = temp,
                    depth = depth,
                    clarityId = clarity?.id
                )

                viewModel.addWater(newWater)
                showAddWaterDialog = !showAddWaterDialog
            },
            onAddWaterClarity = { showAddWaterClarityDialog = true }
        )
    }

    if (showAddWaterClarityDialog) {
        NewWaterClarityDialog(
            maxLength = appSettings.length.maxWaterClarityNameLength,
            onDismiss = {
                showAddWaterClarityDialog = !showAddWaterClarityDialog
            },
            onConfirm = { name ->
                val newWaterClarity = WaterClarity(name = name)
                viewModel.addWaterClarity(newWaterClarity) {
                    viewModel.onPendingWaterClarityId(newWaterClarity.id)
                    showAddWaterClarityDialog = !showAddWaterClarityDialog
                }
            }
        )
    }

    if (showAddSkyConditionDialog) {
        NewSkyConditionDialog(
            maxLength = appSettings.length.maxSkyConditionNameLength,
            onDismiss = { showAddSkyConditionDialog = !showAddSkyConditionDialog },
            onConfirm = { name ->
                val newSkyCondition = SkyCondition(name = name)
                viewModel.addSkyCondition(newSkyCondition) {
                    viewModel.onPendingSkyConditionId(newSkyCondition.id)
                    showAddSkyConditionDialog = !showAddSkyConditionDialog
                }
            }
        )
    }

    if (showAddWeatherDialog) {
        val sortedWeatherList = remember(currentEvent.weatherList) {
            currentEvent.weatherList.sortedByDescending { it.weather.timestamp }
        }

        WeatherDialog(
            initialTemp = sortedWeatherList.firstOrNull()?.weather?.temperature,
            initialSkyCondition = sortedWeatherList.firstOrNull()?.weather?.skyConditionId,
            initialWindDirection = sortedWeatherList.firstOrNull()?.weather?.windDirection,
            initialWindSpeed = sortedWeatherList.firstOrNull()?.weather?.windSpeed,
            initialAtmosphericPressure = sortedWeatherList.firstOrNull()?.weather?.atmosphericPressure,
            initialAirVisibility = sortedWeatherList.firstOrNull()?.weather?.airVisibility,
            initialAirHumidity = sortedWeatherList.firstOrNull()?.weather?.airHumidity,
            allSkyConditions = allSkyConditions,
            pendingSkyCondition = viewModel.pendingSkyConditionId,
            useImperial = useImperial,
            title = if (sortedWeatherList.isEmpty()) { "Set Weather Conditions" } else {"Update Weather Conditions"} ,
            thumbnailProvider = { skyCondition ->
                val thumbnailFlow = remember(skyCondition.id) {
                    viewModel.skyConditionThumbnail(skyCondition.id)
                }
                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                ThumbnailBox(
                    thumbnail = thumbnail,
                    imageVector = AppIcons.Default.Weather,
                    modifier = Modifier.size(48.dp)
                )
            },
            onToggleImperialUnits = { onToggleImperialUnits() },
            onAddSkyCondition = {
                viewModel.onPendingSkyConditionId(null)
                showAddSkyConditionDialog = true
            },
            onConfirm = { temp, skyCondition, windDirection, windSpeed, atmosphericPressure, airVisibility, airHumidity ->
                viewModel.addWeather(
                    Weather(
                        tripId = currentEvent.event.tripId,
                        eventId = currentEvent.event.id,
                        temperature = temp,
                        skyConditionId = skyCondition,
                        windDirection = windDirection,
                        windSpeed = windSpeed,
                        atmosphericPressure = atmosphericPressure,
                        airVisibility = airVisibility,
                        airHumidity = airHumidity)
                )
                viewModel.onPendingSkyConditionId(null)
                showAddWeatherDialog = !showAddWeatherDialog
            },
            onDismiss = { showAddWeatherDialog = !showAddWeatherDialog }
        )
    }

}
@Composable
fun ActiveTripGrid(
    waterCount: Int = 0,
    weatherCount: Int = 0,
    onFishClick: () -> Unit,
    onWaterClick: () -> Unit,
    onWeatherClick: () -> Unit,
    containerColor: Color,
    contentColor: Color
) {
    val items = listOf(
        GridParams(
            "Fish",
            AppIcons.Default.LeapingFishWithFins,
            Icons.Default.Add,
            onClink = onFishClick),
        GridParams(
            "Water",
            if (waterCount > 0) AppIcons.Default.WaterSet else AppIcons.Default.Water,
            Icons.Default.Add,
            count = waterCount,
            onClink = onWaterClick),
        GridParams(
            "Weather",
            if (weatherCount > 0) AppIcons.Default.WeatherSet else AppIcons.Default.Weather,
            Icons.Default.Add,
            count = weatherCount,
            onClink = onWeatherClick)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GridItem(items[0], Modifier.weight(1f), containerColor, contentColor, contentColor)
            GridItem(items[1], Modifier.weight(1f), containerColor, contentColor, contentColor)
            GridItem(items[2], Modifier.weight(1f), containerColor, contentColor, contentColor)
        }
    }
}

@Composable
fun DashboardGrid(
    showAll: Boolean,
    onBaitsClick: () -> Unit,
    onBodiesOfWaterClick: () -> Unit,
    onFishClick: () -> Unit,
    onFishermenClick: () -> Unit,
    onFishingMethodsClick: () -> Unit,
    onLuresClick: () -> Unit,
    onLimitsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSkyConditionsClick: () -> Unit,
    onSpeciesClick: () -> Unit,
    onTripsClick: () -> Unit,
    onWaterClarityClick: () -> Unit
) {
    val items = listOf(
        GridParams("Trips", AppIcons.Default.Boat, onClink = onTripsClick),
        GridParams("Species", AppIcons.Default.Species, onClink = onSpeciesClick),
        GridParams("Lures", AppIcons.Default.Lure, onClink = onLuresClick),
        GridParams("Fishermen", AppIcons.Default.Fisherman, onClink = onFishermenClick),
        GridParams("Fish", AppIcons.Default.LeapingFishWithFins, onClink = onFishClick),
        GridParams("Baits", AppIcons.Default.Worm, onClink = onBaitsClick),
        GridParams("Bodies of Water", AppIcons.Default.BodyOfWater, onClink = onBodiesOfWaterClick),
        GridParams("Limits", AppIcons.Default.Reports, onClink = onLimitsClick, iconOverride = true),
        GridParams("Fishing Methods", AppIcons.Default.FishingRod, onClink = onFishingMethodsClick),
        GridParams("Water Clarity", AppIcons.Default.WaterSet, onClink = onWaterClarityClick),
        GridParams("Weather", AppIcons.Default.WeatherSet, onClink = onSkyConditionsClick),
        GridParams("Settings", AppIcons.Default.Settings, onClink = onSettingsClick)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GridItem(items[0], Modifier.weight(1f))
            GridItem(items[1], Modifier.weight(1f))
            GridItem(items[2], Modifier.weight(1f))
        }
        AnimatedVisibility(visible = showAll) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GridItem(items[3], Modifier.weight(1f))
                    GridItem(items[4], Modifier.weight(1f))
                    GridItem(items[5], Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GridItem(items[6], Modifier.weight(1f))
                    GridItem(items[7], Modifier.weight(1f))
                    GridItem(items[8], Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GridItem(items[9], Modifier.weight(1f))
                    GridItem(items[10], Modifier.weight(1f))
                    GridItem(items[11], Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GridItem(
    item: GridParams,
    modifier: Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.primary
) {
    OutlinedCard(
        onClick = item.onClink,
        modifier = modifier.height(100.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(1.dp, color = borderColor),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (item.iconOverride) {
                    StatusGumball(
                        status = GumballStatus.GOOD,
                        size = 32.dp,
                        borderWidth = 2.dp,
                        borderColor = getOnCardSecondaryColor()
                    )
                } else {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                }

                if (item.count > 0) {
                    Surface(
                        shape = CircleShape,
                        color = contentColor,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(
                                x = (12).dp,
                                y = (-4).dp
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                .padding(horizontal = 4.dp), // Extra horizontal padding for double-digit counts (e.g., "12")
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Normal,
                                color = containerColor,
                            )
                        }
                    }
                }

                if (item.iconOverlay != null) {
                    Surface(
                        shape = CircleShape,
                        color = containerColor,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 4.dp) // Adjust offset to position on the edge
                    ) {
                        Icon(
                            imageVector = item.iconOverlay,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Text(item.text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun NewTripHeroCard(onCreateClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { onCreateClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary, // Michigan Blue
            contentColor = MaterialTheme.colorScheme.onSecondary
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = "Add Trip",
                    tint = MaterialTheme.colorScheme.onPrimary, // Maize accent
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Start a New Adventure",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "No trip active. Tap to begin!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun UpcomingTripChip(
    trip: Trip,
    onTripClick: (String) -> Unit
) {
    val dateString = java.text.SimpleDateFormat("MMM dd, HH:mm", LocalLocale.current.platformLocale)
        .format(java.util.Date(trip.startDate))

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = getCardColor(),
        border = BorderStroke(1.dp, getCardBorderColor()),
        modifier = Modifier.width(140.dp).clickable{onTripClick(trip.id)}
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = dateString,
                style = MaterialTheme.typography.labelSmall,
                color = getOnCardSecondaryColor()
            )
            Text(
                text = trip.name,
                style = MaterialTheme.typography.bodyLarge,
                color = getOnCardColor(),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun UpcomingEventChip(
    tripName: String,
    eventName: String,
    eventTime: Long,
    onEventClick: () -> Unit
) {
    val dateString = java.text.SimpleDateFormat("MMM dd, HH:mm", LocalLocale.current.platformLocale)
        .format(java.util.Date(eventTime))

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = getCardColor(),
        border = BorderStroke(1.dp, getCardBorderColor()),
        modifier = Modifier.width(140.dp).clickable{ onEventClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = dateString,
                style = MaterialTheme.typography.labelSmall,
                color = getOnCardSecondaryColor()
            )
            Text(
                text = tripName,
                style = MaterialTheme.typography.bodyLarge,
                color = getOnCardColor(),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = eventName,
                style = MaterialTheme.typography.bodyLarge,
                color = getOnCardColor(),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CenteredRowText(
    mainText: String,
    modifier: Modifier = Modifier,
    prefixText: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    onIconClick: (() ->Unit)? = null
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (prefixText != null) {
                Text(
                    text = prefixText,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(8.dp))
            }

            Text(
                text = mainText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = { onClick() })
            )

            if (prefixText != null) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = prefixText,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.alpha(0f)
                )
            }
        }
        if (icon != null && onIconClick != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable(
                        onClick = onIconClick,
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Text Action"
                )
            }
        }
    }
}