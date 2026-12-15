package com.funjim.fishstory.ui.screens.details

import com.funjim.fishstory.ui.dialogs.DeleteDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.BodyOfWater
import com.funjim.fishstory.model.EventSummary
import com.funjim.fishstory.model.EventWithInfo
import com.funjim.fishstory.model.Fisherman
import com.funjim.fishstory.model.LimitWithSpecies
import com.funjim.fishstory.model.LimitScope
import com.funjim.fishstory.model.SkyCondition
import com.funjim.fishstory.model.Species
import com.funjim.fishstory.model.TackleBox
import com.funjim.fishstory.model.Trip
import com.funjim.fishstory.model.Water
import com.funjim.fishstory.model.WaterClarity
import com.funjim.fishstory.model.Weather
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.sections.BodyOfWaterSummarySection
import com.funjim.fishstory.ui.sections.FishermanSummarySection
import com.funjim.fishstory.ui.sections.LimitSummarySection
import com.funjim.fishstory.ui.sections.NoteSection
import com.funjim.fishstory.ui.sections.SpeciesSummarySection
import com.funjim.fishstory.ui.sections.WaterSummarySection
import com.funjim.fishstory.ui.sections.WeatherSummarySection
import com.funjim.fishstory.ui.utils.CategoryChipConfig
import com.funjim.fishstory.ui.utils.CategoryRow
import com.funjim.fishstory.ui.utils.CategoryType
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.PhotoPickerRow
import com.funjim.fishstory.ui.cards.EventItem
import com.funjim.fishstory.ui.utils.FishFilter
import com.funjim.fishstory.ui.utils.NotesIconButton
import com.funjim.fishstory.ui.utils.StatusGumball
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.cards.TripHighlightCard
import com.funjim.fishstory.ui.crud.NewBodyOfWaterDialog
import com.funjim.fishstory.ui.crud.NewFishermanDialog
import com.funjim.fishstory.ui.crud.NewNoteDialog
import com.funjim.fishstory.ui.crud.NewSkyConditionDialog
import com.funjim.fishstory.ui.crud.NewSpeciesDialog
import com.funjim.fishstory.ui.crud.NewWaterClarityDialog
import com.funjim.fishstory.ui.crud.EditNoteDialog
import com.funjim.fishstory.ui.crud.EditTripDialog
import com.funjim.fishstory.ui.crud.LimitDialog
import com.funjim.fishstory.ui.crud.NotesDialog
import com.funjim.fishstory.ui.crud.WaterDialog
import com.funjim.fishstory.ui.crud.WeatherDialog
import com.funjim.fishstory.ui.utils.getMainButtonColor
import com.funjim.fishstory.ui.utils.getOnCardSecondaryColor
import com.funjim.fishstory.ui.utils.getOnMainButtonColor
import com.funjim.fishstory.ui.utils.getOnMainColor
import com.funjim.fishstory.ui.utils.getOnSecondaryColor
import com.funjim.fishstory.ui.utils.rememberGumballStatus
import com.funjim.fishstory.ui.utils.rememberLocationPickerState
import com.funjim.fishstory.ui.selection.BodyOfWaterSelection
import com.funjim.fishstory.ui.selection.FishermanSelection
import com.funjim.fishstory.ui.selection.SpeciesSelection
import com.funjim.fishstory.viewmodels.TripDetailsUiState
import com.funjim.fishstory.viewmodels.TripDetailsViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.net.toUri
import com.funjim.fishstory.database.entity.TackleBoxStatus
import com.funjim.fishstory.model.TripNote
import com.funjim.fishstory.model.TripPhoto
import com.funjim.fishstory.model.WaterSummary
import com.funjim.fishstory.model.WeatherSummary
import com.funjim.fishstory.ui.crud.NewTackleBox
import com.funjim.fishstory.ui.dialogs.GeneralDialog
import com.funjim.fishstory.ui.selection.LimitSelection
import com.funjim.fishstory.ui.utils.BadgeHelp
import com.funjim.fishstory.ui.utils.CategoryCarousel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailsScreen(
    viewModel: TripDetailsViewModel,
    tripId: String,
    navigateToFishList: (FishFilter) -> Unit,
    navigateToAddEvent: (String) -> Unit,
    navigateToEventDetails: (String, CategoryType) -> Unit,
    navigateToAddLures: (TackleBox) -> Unit,
    navigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }

    val isExporting = viewModel.isExporting

    LaunchedEffect(Unit) {
        viewModel.snackBarMessage.collect { message ->
            snackBarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = (isExporting)) {
        // Do nothing when back is pressed, preventing navigation away
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val dateTimeFormatter = remember {
        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    }
    val now = System.currentTimeMillis()

    val hasLocationPermission by viewModel.hasLocationPermission.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val showSmartTackleBoxPrompt = viewModel.showSmartTackleBoxPrompt
    var includeEventsCheckbox by remember { mutableStateOf(true) }

    var menuExpanded by remember { mutableStateOf(false) }

    var selectedTrip by remember { mutableStateOf<Trip?>(null) }

    var bodyOfWaterToDelete by remember { mutableStateOf<BodyOfWater?>(null) }
    var showDeleteBodyOfWaterDialog by remember { mutableStateOf(false) }
    var eventToDelete by remember { mutableStateOf<EventSummary?>(null) }
    var showDeleteEventDialog by remember { mutableStateOf(false) }
    var fishermanToDelete by remember { mutableStateOf<Fisherman?>(null) }
    var showDeleteFishermanDialog by remember { mutableStateOf(false) }
    var limitToDelete by remember { mutableStateOf<LimitWithSpecies?>(null) }
    var showDeleteLimitDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<TripNote?>(null) }
    var showDeleteNoteDialog by remember { mutableStateOf(false) }
    var speciesToDelete by remember { mutableStateOf<Species?>(null) }
    var showDeleteSpeciesDialog by remember { mutableStateOf(false) }
    var waterToDelete by remember { mutableStateOf<WaterSummary?>(null) }
    var showDeleteWaterDialog by remember { mutableStateOf(false) }
    var weatherToDelete by remember { mutableStateOf<WeatherSummary?>(null) }
    var showDeleteWeatherDialog by remember { mutableStateOf(false) }

    var showEditLimitDialog by remember { mutableStateOf(false) }
    var limitToEdit by remember { mutableStateOf<LimitWithSpecies?>(null) }
    var showEditNoteDialog by remember { mutableStateOf(false) }
    var noteToEdit by remember { mutableStateOf<TripNote?>(null) }

    var showEditWaterDialog by remember { mutableStateOf(false) }
    var waterToEdit by remember { mutableStateOf<Water?>(null) }
    var showEditWeatherDialog by remember { mutableStateOf(false) }
    var weatherToEdit by remember { mutableStateOf<Weather?>(null) }

    var eventToUpdateLocation by remember { mutableStateOf<EventSummary?>(null) }

    var showAddBodyOfWaterToUpdate by remember { mutableStateOf(false) }
    var bodyOfWaterToUpdateAll by remember { mutableStateOf<BodyOfWater?>(null) }

    var showAddLimitDialog by remember { mutableStateOf(false) }
    var showAddBodyOfWaterDialog by remember { mutableStateOf(false) }
    var showAddFishermanDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddSpeciesDialog by remember { mutableStateOf(false) }
    var showAddWaterClarityDialog by remember { mutableStateOf(false) }
    var showAddSkyConditionDialog by remember { mutableStateOf(false) }

    var showEditTripDialog by remember { mutableStateOf(false) }
    var showDeleteTripDialog by remember { mutableStateOf(false) }

    var showBodyOfWaterSelection by remember { mutableStateOf(false) }
    var showFishermanSelection by remember { mutableStateOf(false) }
    var showLimitSelection by remember { mutableStateOf(false) }
    var showSpeciesSelection by remember { mutableStateOf(false) }

    var showNotesDialog by remember { mutableStateOf(false) }

    var showAddTackleBoxDialog by remember { mutableStateOf(false) }
    var showSelectTackleBoxDialog by remember { mutableStateOf(false) }
    var selectedFisherman by remember { mutableStateOf<Fisherman?>(null) }
    var selectedTackleBox by remember { mutableStateOf<String?>(null) }

    val deviceLocation by viewModel.deviceLocation.collectAsStateWithLifecycle()
    val locationPicker = rememberLocationPickerState(
        deviceLocation = deviceLocation?.let { it.latitude to it.longitude },
        existingLat = selectedTrip?.latitude,  // Passed from your DB object
        existingLng = selectedTrip?.longitude,
        onFetchLocation = { scope.launch { viewModel.fetchDeviceLocationOnce() } },
        onLocationConfirmed = { lat, lng ->
            selectedTrip?.let { trip ->
                scope.launch {
                    viewModel.saveTrip(trip.copy(latitude = lat, longitude = lng))
                }
            }
        }
    )

    val locationPickerEvent = rememberLocationPickerState(
        deviceLocation = deviceLocation?.let { it.latitude to it.longitude },
        existingLat = eventToUpdateLocation?.event?.latitude,  // Passed from your DB object
        existingLng = eventToUpdateLocation?.event?.longitude,
        onFetchLocation = { scope.launch { viewModel.fetchDeviceLocationOnce() } },
        onLocationConfirmed = { lat, lng ->
            eventToUpdateLocation?.event?.let { event ->
                scope.launch {
                    viewModel.upsertEvent(event.copy(latitude = lat, longitude = lng))
                }
            }
        }
    )

    val saveFileLauncher: ActivityResultLauncher<String> = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportTrip(context, uri)
        }
    }

    val uiState by viewModel.uiDetailState.collectAsStateWithLifecycle()

    val allBodiesOfWater by viewModel.allBodiesOfWater.collectAsStateWithLifecycle()
    val allFishermen by viewModel.fishermen.collectAsStateWithLifecycle(emptyList())
    val allLimits by viewModel.allLimits.collectAsStateWithLifecycle(emptyList())
    val allSpecies by viewModel.allSpecies.collectAsStateWithLifecycle()
    val allSkyConditions by viewModel.allSkyConditions.collectAsStateWithLifecycle()
    val allWaterClarity by viewModel.allWaterClarity.collectAsStateWithLifecycle()

    val bodyOfWaterSummaries by viewModel.bodyOfWaterSummaries.collectAsStateWithLifecycle()
    val fishermanSummaries by viewModel.fishermanSummaries.collectAsStateWithLifecycle()
    val limitSummaries by viewModel.limitSummaries.collectAsStateWithLifecycle()
    val targetSpeciesSummaries by viewModel.targetSpeciesSummaries.collectAsStateWithLifecycle()
    val waterSummaries by viewModel.waterSummaries.collectAsStateWithLifecycle()
    val weatherSummaries by viewModel.weatherSummaries.collectAsStateWithLifecycle()

    val tackleBoxMap by viewModel.tripTackleBoxMap.collectAsState()

    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val showPhotos by viewModel.showPhotos.collectAsStateWithLifecycle()

    var bodyOfWaterForPhoto by remember { mutableStateOf<BodyOfWater?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val item = bodyOfWaterForPhoto
        if (uri != null && item != null) {
            viewModel.updateBodyOfWaterThumbnail(item.id, uri)
        }
        bodyOfWaterForPhoto = null
    }

    var speciesForPhoto by remember { mutableStateOf<Species?>(null) }
    val speciesPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val item = speciesForPhoto
        if (uri != null && item != null) {
            viewModel.updateSpeciesThumbnail(item.id, uri)
        }
        speciesForPhoto = null
    }

    when (val state = uiState) {
        is TripDetailsUiState.Loading -> {
            // Keeps the screen entirely blank or showing a spinner
            // until all 3 database points arrive
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is TripDetailsUiState.Success -> {
            val trip = state.details.trip
            selectedTrip = trip
            val details = state.details
            val summary = state.summary
            val eventSummaries = state.eventSummaries

            val events: List<EventWithInfo> = details.events

            val bodyOfWaterUsageMap: Map<String, Int> = events
                .flatMap { it.bodiesOfWater }
                .groupingBy { it.id }
                .eachCount() // Returns a Map<String, Int> where Key = bodyOfWaterId, Value = count

            val fishermanUsageMap: Map<String, Int> = events
                .flatMap { it.fishermen }
                .groupingBy { it.id }
                .eachCount() // Returns a Map<String, Int> where Key = fishermanId, Value = count

            val limitUsageMap: Map<String, Int> = limitSummaries
                .associate { it.limit.id to it.summaryList.size }

            val speciesUsageMap: Map<String, Int> = events
                .flatMap { it.targetSpecies }
                .groupingBy { it.id }
                .eachCount() // Returns a Map<String, Int> where Key = speciesId, Value = count

            val sortedBodyOfWaterList = remember(bodyOfWaterSummaries) {
                bodyOfWaterSummaries.sortedBy { it.bodyOfWater.name }
            }
            val sortedFishermen = remember(allFishermen) {
                allFishermen.sortedBy { it.fullName }
            }
            val sortedLimits = remember(allLimits) {
                allLimits.sortedBy { it.name }
            }
            val sortedNotes = remember(details.notes) {
                details.notes.sortedByDescending { it.timestamp }
            }
            val sortedFishermanList = remember(fishermanSummaries) {
                fishermanSummaries.sortedBy { it.fisherman.fullName }
            }
            val sortedTargetSpeciesList = remember(targetSpeciesSummaries) {
                targetSpeciesSummaries.sortedBy { it.species.name }
            }
            val sortedWaterList = remember(waterSummaries) {
                waterSummaries.sortedByDescending { it.water.timestamp }
            }
            val sortedWeatherList = remember(weatherSummaries) {
                weatherSummaries.sortedByDescending { it.weather.timestamp }
            }

            val limitExceedCount = limitSummaries.sumOf { it.limitExceededCount }
            val limitReachedCount = limitSummaries.sumOf { it.limitReachedCount }
            val limitCount = limitSummaries.sumOf { it.limitCount }

            val gumballStatus = rememberGumballStatus(
                limitExceededCount = limitExceedCount,
                limitReachedCount = limitReachedCount,
                limitCount = limitCount
            )

            val categoryConfigs = remember(
                sortedBodyOfWaterList,
                sortedFishermanList,
                gumballStatus,
                limitSummaries,
                sortedNotes,
                sortedTargetSpeciesList,
                sortedWaterList,
                sortedWeatherList,
                details.targetSpecies,
                details.bodiesOfWater,
                summary.fishermanCount,
                eventSummaries.size
            ) {
                listOf(
                    CategoryChipConfig(
                        category = CategoryType.BODIES_OF_WATER,
                        icon = { Icon(
                            AppIcons.Default.BodyOfWater,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        ) },
                        count = sortedBodyOfWaterList.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.EVENTS,
                        icon = { Icon(
                            AppIcons.Default.CanoeEmpty,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        ) },
                        count = eventSummaries.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.FISHERMEN,
                        icon = { Icon(
                            AppIcons.Default.Fisherman,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        ) },
                        count = sortedFishermanList.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.LIMITS,
                        icon = {
                            StatusGumball(
                                status = gumballStatus,
                                size = 18.dp,
                                borderWidth = 2.dp,
                                borderColor = getOnCardSecondaryColor()
                            )
                        },
                        count = limitSummaries.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.NOTES,
                        icon = { Icon(
                            AppIcons.Default.Notes,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        ) },
                        count = sortedNotes.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.TARGET_SPECIES,
                        icon = { Icon(
                            AppIcons.Default.TargetFish,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        ) },
                        count = sortedTargetSpeciesList.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.WATER,
                        icon = { Icon(
                            AppIcons.Default.WaterSet,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        ) },
                        count = sortedWaterList.size
                    ),
                    CategoryChipConfig(
                        category = CategoryType.WEATHER,
                        icon = {
                            Icon(
                                AppIcons.Default.WeatherSet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        count = sortedWeatherList.size
                    )
                )
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Trip Details") },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        navigationIcon = {
                            IconButton(onClick = navigateBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        },
                        actions = {
                            when (selectedCategory) {
                                CategoryType.BODIES_OF_WATER -> {
                                    IconButton(onClick = { showBodyOfWaterSelection = true }) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                AppIcons.Default.BodyOfWater,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp))

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .offset(x = 4.dp, y = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Body of Water",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                CategoryType.EVENTS -> {
                                    IconButton(onClick = { navigateToAddEvent(tripId) }) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                AppIcons.Default.CanoeEmpty,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp))

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .offset(x = 4.dp, y = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Event",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                CategoryType.FISHERMEN -> {
                                    IconButton(onClick = { showFishermanSelection = true }) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                AppIcons.Default.Fisherman,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp))

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .offset(x = 4.dp, y = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Fisherman",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                CategoryType.LIMITS -> {
                                    IconButton(onClick = { showLimitSelection = true }) {
                                        Box(contentAlignment = Alignment.Center) {
                                            StatusGumball(
                                                status = gumballStatus,
                                                size = 28.dp,
                                                borderWidth = 2.dp,
                                                borderColor = getOnCardSecondaryColor()
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .offset(x = 4.dp, y = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Limit",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                CategoryType.NOTES -> {
                                    IconButton(onClick = { showAddNoteDialog = true }) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                AppIcons.Default.Notes,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp))

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .offset(x = 4.dp, y = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Note",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                CategoryType.TARGET_SPECIES -> {
                                    IconButton(onClick = { showSpeciesSelection = true }) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                AppIcons.Default.TargetFish,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp))

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .offset(x = 4.dp, y = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Species",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                CategoryType.WATER -> {}
                                CategoryType.WEATHER -> {}
                            }
                            Box(modifier = Modifier.size(32.dp)) {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        Icons.Default.MoreVert,
                                        contentDescription = "More"
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit") },
                                        onClick = {
                                            menuExpanded = false
                                            showEditTripDialog = true
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit Trip"
                                            )
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = { Text("Export") },
                                        onClick = {
                                            menuExpanded = false
                                            saveFileLauncher.launch("trip_export.json")
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.ImportExport,
                                                contentDescription = "Export Trip"
                                            )
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            if (showPhotos) Text("Hide Photos")
                                            else Text("Show Photos") },
                                        onClick = {
                                            menuExpanded = false
                                            viewModel.toggleShowPhotos()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (showPhotos) Icons.Default.VisibilityOff
                                                else Icons.Default.Visibility,
                                                contentDescription = null
                                            )
                                        }
                                    )

                                    if (hasLocationPermission) {
                                        DropdownMenuItem(
                                            text = { Text("Use Current Location") },
                                            onClick = {
                                                menuExpanded = false
                                                scope.launch {
                                                    val location = viewModel.fetchLocation()
                                                    if (location != null) {
                                                        viewModel.saveTrip(
                                                            trip.copy(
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
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.MyLocation,
                                                    contentDescription = null,
                                                    tint =
                                                        if (trip.latitude != null) Color(0xFF4CAF50)
                                                        else LocalContentColor.current
                                                )
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Select on Map") },
                                        onClick = {
                                            menuExpanded = false
                                            locationPicker.openPicker()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Map,
                                                contentDescription = null,
                                                tint =
                                                    if (trip.latitude != null) Color(0xFF4CAF50)
                                                    else LocalContentColor.current
                                            )
                                        }
                                    )
                                    if (trip.latitude != null) {
                                        DropdownMenuItem(
                                            text = { Text("Clear Location") },
                                            onClick = {
                                                menuExpanded = false
                                                scope.launch {
                                                    viewModel.saveTrip(
                                                        trip.copy(
                                                            latitude = null,
                                                            longitude = null
                                                        )
                                                    )
                                                    Toast.makeText(
                                                        context,
                                                        "Location cleared",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.LocationOff,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        )
                                    }

                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        onClick = {
                                            menuExpanded = false
                                            showDeleteTripDialog = true
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete Trip",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    )
                },
                snackbarHost = { SnackbarHost(snackBarHostState) }
            ) { padding ->
                Column(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    horizontalAlignment = Alignment.Start
                ) {
                    val thumbnail by viewModel.getTripThumbnail().collectAsState(initial = null)

                    LazyColumn(horizontalAlignment = Alignment.Start) {
                        item {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.Boat,
                                    modifier = Modifier.size(64.dp),
                                    onClick = { viewModel.toggleShowPhotos()
                                    }
                                )
                                Text(
                                    text = details.trip.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = getOnMainColor(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Start: ${dateTimeFormatter.format(Date(details.trip.startDate))}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = getOnSecondaryColor()
                                    )
                                    Text(
                                        text = "End: ${dateTimeFormatter.format(Date(details.trip.endDate))}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = getOnSecondaryColor()
                                    )
                                }
                                if (details.trip.latitude != null && details.trip.longitude != null) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "View on map",
                                        tint = getOnMainColor(),
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable {
                                                val mapUri =
                                                    "https://www.google.com/maps/search/?api=1&query=${details.trip.latitude},${details.trip.longitude}".toUri()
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
                                    )
                                }
                                NotesIconButton(
                                    noteCount = details.notes.size,
                                    onClick = { showNotesDialog = true }
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp),
                                thickness = 1.dp,
                                color = getOnMainColor()
                            )

                            AnimatedVisibility(visible = showPhotos) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    PhotoPickerRow(
                                        photos = details.photos,
                                        onPhotoSelected = { uri ->
                                            viewModel.addTripPhoto(tripId = tripId, uri = uri)
                                        },
                                        onPhotoTaken = { uri ->
                                            viewModel.addTripPhoto(
                                                tripId = tripId,
                                                uri = uri
                                            )
                                        },
                                        onSetThumbnail = { photo ->
                                            viewModel.setTripThumbnail(photo as TripPhoto)
                                        },
                                        onPhotoDeleted = { photo ->
                                            viewModel.deleteTripPhoto(photo as TripPhoto)
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier
                                            .padding(start = 8.dp, end = 8.dp, top = 8.dp),
                                        thickness = 1.dp,
                                        color = getOnMainColor()
                                    )
                                }
                            }

                            if (summary.fishCaught != 0 || now >= trip.startDate) {
                                TripHighlightCard(
                                    summary = summary,
                                    expanded = appSettings.display.expandHighlightCards,
                                    useImperial = appSettings.display.useImperialUnits,
                                    onClick = {
                                        navigateToFishList(FishFilter(
                                            tripId = trip.id)
                                        )
                                    },
                                    onFishClick = {
                                        navigateToFishList(FishFilter(
                                            tripId = trip.id)
                                        )
                                    },
                                    onTargetFishClick = {
                                        navigateToFishList(FishFilter(
                                            tripId = trip.id,
                                            targetOnly = true)
                                        )
                                    },
                                    onToggleExpanded = {
                                        viewModel.toggleExpandHighlightCards()
                                    }
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                                    thickness = 1.dp,
                                    color = getOnMainColor()
                                )
                            }

                            if (!appSettings.display.showAllCategories) {
                                CategoryCarousel(
                                    categories = categoryConfigs,
                                    selectedCategory = selectedCategory,
                                    onCategorySelected = viewModel::onCategorySelected,
                                    onExpand = { viewModel.toggleShowAllCategories() }
                                )
                            } else {
                                CategoryRow(
                                    categories = categoryConfigs,
                                    selectedCategory = selectedCategory,
                                    onCategorySelected = viewModel::onCategorySelected,
                                    onCollapse = { viewModel.toggleShowAllCategories() }
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                                thickness = 1.dp,
                                color = getOnMainColor()
                            )

                            Crossfade(
                                targetState = selectedCategory,
                                label = "CategoryTransition",
                                modifier = Modifier.fillMaxWidth()
                            ) { category ->
                                when (category) {
                                    CategoryType.BODIES_OF_WATER -> {
                                        BodyOfWaterSummarySection(
                                            list = sortedBodyOfWaterList,
                                            verbose = appSettings.display.verboseCards,
                                            showHelp = appSettings.display.showHelp,
                                            modifier = Modifier.padding(
                                                vertical = 8.dp,
                                                horizontal = 8.dp
                                            ),
                                            emptyText = "No bodies of water selected.",
                                            helpText = """Bodies of water are where you're actively fishing. 
Selecting them places those bodies of water at the top of the list when logging catches for quicker entry.""",
                                            thumbnailFlow = { bodyOfWater ->
                                                viewModel.getBodyOfWaterThumbnail(bodyOfWater.id)
                                            },
                                            onAdd = { showBodyOfWaterSelection = true },
                                            onClearThumbnail = { bodyOfWater ->
                                                viewModel.deleteBodyOfWaterThumbnail(bodyOfWater.id)
                                            },
                                            onClick = { bodyOfWater ->
                                                bodyOfWaterToUpdateAll = bodyOfWater
                                                showAddBodyOfWaterToUpdate = true
                                            },
                                            onDelete = { bodyOfWater ->
                                                bodyOfWaterToDelete = bodyOfWater
                                                showDeleteBodyOfWaterDialog = true
                                            },
                                            onFishClick = { bodyOfWater, target ->
                                                navigateToFishList(FishFilter(
                                                    tripId = trip.id,
                                                    bodyOfWaterId = bodyOfWater.id,
                                                    targetOnly = target)
                                                )
                                            },
                                            onSetThumbnail = { bodyOfWater ->
                                                bodyOfWaterForPhoto = bodyOfWater
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            onToggleHelp = { viewModel.toggleHelp() }
                                        )
                                    }

                                    CategoryType.EVENTS -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    vertical = 8.dp,
                                                    horizontal = 8.dp
                                                ),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Events",
                                                        style = MaterialTheme.typography.titleMedium
                                                    )
                                                    if (eventSummaries.size > 1) {
                                                        BadgeCount(
                                                            count = eventSummaries.size,
                                                            badgeColor = getMainButtonColor(),
                                                            textColor = getOnMainButtonColor()
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.weight(1f))

                                                BadgeHelp(
                                                    selected = appSettings.display.showHelp,
                                                    badgeColor = getMainButtonColor(),
                                                    textColor = getOnMainButtonColor(),
                                                    textStyle = MaterialTheme.typography.titleMedium,
                                                    size = 24.dp,
                                                    onClick = { viewModel.toggleHelp() }
                                                )

                                                Spacer(modifier = Modifier.width(8.dp))

                                                IconButton(
                                                    onClick = {
                                                        navigateToAddEvent(tripId)
                                                    },
                                                    colors = IconButtonDefaults.iconButtonColors(
                                                        containerColor = getMainButtonColor(),
                                                        contentColor = getOnMainButtonColor()
                                                    ),
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Add,
                                                        contentDescription = "Add Event"
                                                    )
                                                }
                                            }
                                            val totalItems = eventSummaries.size
                                            if (totalItems == 0) {
                                                Text(
                                                    text = "No events created.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = getOnSecondaryColor(),
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )
                                                Text(
                                                    text = "Events mark the times you are actively fishing, allowing caught fish to be logged and linked to specific fishing sessions.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = getOnSecondaryColor(),
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )
                                            } else {
                                                Column(
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    if (appSettings.display.showHelp) {
                                                        Text(
                                                            text = "Events mark the times you are actively fishing, allowing caught fish to be logged and linked to specific fishing sessions.",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = getOnSecondaryColor(),
                                                            modifier = Modifier.padding(horizontal = 8.dp)
                                                        )
                                                    }
                                                    eventSummaries.forEachIndexed { index, eventSummary ->
                                                        EventItem(
                                                            item = eventSummary,
                                                            verbose = appSettings.display.verboseCards,
//                                                            modifier = Modifier.padding(vertical = 4.dp),
                                                            index = index,
                                                            totalItems = totalItems,
                                                            thumbnailFlow = viewModel.getEventThumbnail(
                                                                eventSummary.event.id
                                                            ),
                                                            photosFlow = viewModel.getEventPhotos(
                                                                eventSummary.event.id
                                                            ),
                                                            showPhotoPicker = true,
                                                            onClick = {
                                                                navigateToEventDetails(
                                                                    eventSummary.event.id,
                                                                    CategoryType.TARGET_SPECIES
                                                                )
                                                            },
                                                            onFishClick = { _, _, targetOnly ->
                                                                navigateToFishList(
                                                                    FishFilter(
                                                                        tripId = trip.id,
                                                                        eventId = eventSummary.event.id,
                                                                        targetOnly = targetOnly
                                                                    )
                                                                )
                                                            },
                                                            onFishermanClick = {
                                                                navigateToEventDetails(
                                                                    eventSummary.event.id,
                                                                    CategoryType.FISHERMEN
                                                                )
                                                            },
                                                            onPhotoAdded = {
                                                                viewModel.addEventPhoto(
                                                                    eventSummary.event.id,
                                                                    it
                                                                )
                                                            },
                                                            onPhotoTaken = {
                                                                viewModel.addEventPhoto(
                                                                    eventSummary.event.id,
                                                                    it
                                                                )
                                                            },
                                                            onSetThumbnail = { photo ->
                                                                viewModel.setEventThumbnail(photo)
                                                            },
                                                            onPhotoDeleted = { photo ->
                                                                viewModel.deleteEventPhoto(photo)
                                                            },
                                                            onDelete = {
                                                                eventToDelete = eventSummary
                                                                showDeleteEventDialog = true
                                                            },
                                                            onSetLocation = if (hasLocationPermission) {
                                                                {
                                                                    scope.launch {
                                                                        val location =
                                                                            viewModel.fetchLocation()
                                                                        if (location != null) {
                                                                            viewModel.upsertEvent(
                                                                                eventSummary.event.copy(
                                                                                    latitude = location.latitude,
                                                                                    longitude = location.longitude
                                                                                )
                                                                            )
                                                                            Toast.makeText(
                                                                                context,
                                                                                "Location updated",
                                                                                Toast.LENGTH_SHORT
                                                                            ).show()
                                                                        }
                                                                    }
                                                                }
                                                            } else null,
                                                            onSelectLocation = {
                                                                eventToUpdateLocation = eventSummary
                                                                locationPickerEvent.openPicker()
                                                            },
                                                            onUseTripLocation = if (details.trip.latitude != null) {
                                                                {
                                                                    scope.launch {
                                                                        viewModel.upsertEvent(
                                                                            eventSummary.event.copy(
                                                                                latitude = details.trip.latitude,
                                                                                longitude = details.trip.longitude
                                                                            )
                                                                        )
                                                                    }
                                                                }
                                                            } else null,
                                                            onClearLocation = {
                                                                scope.launch {
                                                                    viewModel.upsertEvent(
                                                                        eventSummary.event.copy(
                                                                            latitude = null,
                                                                            longitude = null
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    CategoryType.FISHERMEN -> {
                                        Column {
                                            FishermanSummarySection(
                                                list = sortedFishermanList,
                                                verbose = appSettings.display.verboseCards,
                                                showHelp = appSettings.display.showHelp,
                                                modifier = Modifier.padding(
                                                    vertical = 8.dp,
                                                    horizontal = 8.dp
                                                ),
                                                emptyText = "No fishermen selected.",
                                                helpText = """At least one participant must be added to this trip.
Logging catches will be restricted to the selected fishermen. You can assign a tackle box to each fisherman to filter available lures, or leave it unassigned to make all lures accessible.""",
                                                thumbnailFlow = { fisherman ->
                                                    viewModel.getFishermanThumbnail(fisherman.id)
                                                },
                                                photosFlow = { fisherman ->
                                                    viewModel.getFishermanPhotos(fisherman.id)
                                                },
                                                tackleBoxSelections = tackleBoxMap,
                                                getTackleBoxesForFisherman = { fishermanId ->
                                                    viewModel.getTackleBoxesForFisherman(fishermanId)
                                                        .collectAsState(initial = emptyList()).value
                                                },
                                                getTackleBoxSummary = { fishermanId ->
                                                    viewModel.getTackleBoxSummary(fishermanId)
                                                },
                                                onAdd = {
                                                    showFishermanSelection = true
                                                },
                                                onAddLuresToTackleBox = { tackleBox ->
                                                    navigateToAddLures(tackleBox)
                                                },
                                                onAddTackleBox = { fisherman ->
                                                    selectedFisherman = fisherman
                                                    showAddTackleBoxDialog = true
                                                },
                                                onClick = {},
                                                onDelete = { fisherman ->
                                                    fishermanToDelete = fisherman
                                                    showDeleteFishermanDialog = true
                                                },
                                                onFishClick = { fisherman, lure, target ->
                                                    navigateToFishList(
                                                        FishFilter(
                                                            tripId = trip.id,
                                                            fishermanId = fisherman.id,
                                                            lureId = lure?.id,
                                                            targetOnly = target
                                                        )
                                                    )
                                                },
                                                onPhotoAdded = { fisherman, uri ->
                                                    viewModel.addFishermanPhoto(
                                                        fisherman.id,
                                                        uri
                                                    )
                                                },
                                                onPhotoDeleted = { photo ->
                                                    viewModel.deleteFishermanPhoto(photo)
                                                },
                                                onPhotoTaken = { fisherman, uri ->
                                                    viewModel.addFishermanPhoto(
                                                        fisherman.id,
                                                        uri
                                                    )
                                                },
                                                onSetThumbnail = { photo ->
                                                    viewModel.setFishermanThumbnail(photo)
                                                },
                                                onTackleBoxSelected = { fisherman, tackleBoxId ->
                                                    if (eventSummaries.isEmpty()) {
                                                        viewModel.updateTripFisherman(
                                                            fisherman.id,
                                                            selectedTackleBox,
                                                            false
                                                        )
                                                    } else {
                                                        selectedFisherman = fisherman
                                                        selectedTackleBox = tackleBoxId
                                                        showSelectTackleBoxDialog = true
                                                    }
                                                },
                                                onToggleHelp = { viewModel.toggleHelp() }
                                            )
                                        }
                                    }
                                    CategoryType.LIMITS -> {
                                        LimitSummarySection(
                                            itemList = limitSummaries,
                                            verbose = appSettings.display.verboseCards,
                                            showHelp = appSettings.display.showHelp,
                                            useImperial = appSettings.display.useImperialUnits,
                                            emptyText = "No limits created.",
                                            helpText = """Limits track your total catches to help ensure compliance with local fishing regulations.
                                                |Limits set here automatically apply to all events on this trip.""".trimMargin(),
                                            scope = LimitScope.TRIP,
                                            modifier = Modifier.padding(
                                                vertical = 8.dp,
                                                horizontal = 8.dp
                                            ),
                                            eventThumbnailProvider = { event ->
                                                val thumbnailFlow = remember(event.id) {
                                                    viewModel.getEventThumbnail(event.id)
                                                }

                                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                                ThumbnailBox(
                                                    thumbnail = thumbnail,
                                                    imageVector = AppIcons.Default.CanoeEmpty,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            },
                                            speciesThumbnailProvider = { species ->
                                                val thumbnailFlow = remember(species.id) {
                                                    viewModel.getSpeciesThumbnail(species.id)
                                                }

                                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                                ThumbnailBox(
                                                    thumbnail = thumbnail,
                                                    imageVector = AppIcons.Default.LeapingFishWithFins,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            onAdd = { showLimitSelection = true },
                                            onDelete = { limit ->
                                                limitToDelete = limit
                                                showDeleteLimitDialog = true
                                            },
                                            onEdit = {
                                                limitToEdit = it
                                                showEditLimitDialog = true
                                            },
                                            onToggleHelp = { viewModel.toggleHelp() }
                                        )
                                    }
                                    CategoryType.NOTES -> {
                                        NoteSection(
                                            noteList = sortedNotes,
                                            showHelp = appSettings.display.showHelp,
                                            emptyText = "No notes created.",
                                            helpText = "Notes help you remember specific details and conditions during this trip.",
                                            onAdd = { showAddNoteDialog = true },
                                            onDelete = {
                                                noteToDelete = it as TripNote?
                                                showDeleteNoteDialog = true
                                            },
                                            onEdit = {
                                                noteToEdit = it as TripNote?
                                                showEditNoteDialog = true
                                            },
                                            onToggleHelp = { viewModel.toggleHelp() }
                                        )
                                    }
                                    CategoryType.TARGET_SPECIES -> {
                                        SpeciesSummarySection(
                                            items = sortedTargetSpeciesList,
                                            verbose = appSettings.display.verboseCards,
                                            showHelp = appSettings.display.showHelp,
                                            emptyText = "No target species selected.",
                                            helpText = """Target species are what you're actively fishing for. 
Selecting them places those species at the top of the list when logging catches for quicker entry.""",
                                            modifier = Modifier.padding(
                                                vertical = 8.dp,
                                                horizontal = 8.dp
                                            ),
                                            thumbnailFlow = { species ->
                                                viewModel.getSpeciesThumbnail(species.id)
                                            },
                                            onAdd = { showSpeciesSelection = true },
                                            onClearThumbnail = { species ->
                                                viewModel.deleteSpeciesThumbnail(species.id)
                                            },
                                            onClick = { species ->
                                                navigateToFishList(FishFilter(
                                                    tripId = trip.id,
                                                    speciesId = species.id,
                                                    targetOnly = true)
                                                )
                                            },
                                            onDelete = { species ->
                                                speciesToDelete = species
                                                showDeleteSpeciesDialog = true
                                            },
                                            onSetThumbnail = { species ->
                                                speciesForPhoto = species
                                                speciesPhotoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            onToggleHelp = { viewModel.toggleHelp() },
                                        )
                                    }
                                    CategoryType.WATER -> {
                                        WaterSummarySection(
                                            waterList = sortedWaterList,
                                            verbose = appSettings.display.verboseCards,
                                            preserve = appSettings.fish.preserveFishArtifacts,
                                            showHelp = appSettings.display.showHelp,
                                            emptyText = "No water conditions specified.",
                                            helpText = "Adding water conditions will automatically apply them to any new catches logged for an event.",
                                            useImperial = appSettings.display.useImperialUnits,
                                            onDelete = {
                                                waterToDelete = it
                                                showDeleteWaterDialog = true
                                            },
                                            onEdit = {
                                                waterToEdit = it
                                                showEditWaterDialog = true
                                            },
                                            onFishClick = { water, target ->
                                                navigateToFishList(FishFilter(
                                                    tripId = trip.id,
                                                    waterId = water.id,
                                                    targetOnly = target)
                                                )
                                            },
                                            onThumbnailLongClick = {
                                                viewModel.toggleImperialUnits()
                                            },
                                            onToggleHelp = { viewModel.toggleHelp() }
                                        )
                                    }
                                    CategoryType.WEATHER -> {
                                        WeatherSummarySection(
                                            list = sortedWeatherList,
                                            verbose = appSettings.display.verboseCards,
                                            preserve = appSettings.fish.preserveFishArtifacts,
                                            showHelp = appSettings.display.showHelp,
                                            useImperial = appSettings.display.useImperialUnits,
                                            emptyText = "No weather conditions specified.",
                                            helpText = "Adding weather conditions will automatically apply them to any new catches logged for an event.",
                                            onDelete = {
                                                weatherToDelete = it
                                                showDeleteWeatherDialog = true
                                            },
                                            onEdit = {
                                                weatherToEdit = it
                                                showEditWeatherDialog = true
                                            },
                                            onFishClick = { weather, target ->
                                                navigateToFishList(FishFilter(
                                                    tripId = trip.id,
                                                    weatherId = weather.id,
                                                    targetOnly = target)
                                                )
                                            },
                                            onThumbnailLongClick = {
                                                viewModel.toggleImperialUnits()
                                            },
                                            onToggleHelp = { viewModel.toggleHelp() },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isExporting) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(enabled = false) {},
                        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(24.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                    Text("Exporting event, please wait...")
                                }
                            }
                        }
                    }
                }
            }

            // DELETE CONFIRMATION
            if (showDeleteEventDialog) {
                eventToDelete?.let { item ->
                    DeleteDialog(
                        title = "Delete Event",
                        message = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.fishCaught > 0) {
                                    Text("There ${if (item.fishCaught == 1) "is" else "are"} currently ${item.fishCaught} fish associated with this event. Deleting it will remove that association.")
                                    Text("Deleting this event will delete all fish associated with it.")
                                    Text("Are you sure you want to proceed?")
                                } else {
                                    Text("Are you sure you want to delete this event?")
                                    Text("No fish are currently associated with this event.")
                                }
                            }
                        },
                        onConfirm = {
                            viewModel.deleteEvent(item.event)
                            showDeleteEventDialog = !showDeleteEventDialog
                        },
                        onDismiss = { showDeleteEventDialog = !showDeleteEventDialog }
                    )
                }
            }
            if (showDeleteNoteDialog) {
                noteToDelete?.let { note ->
                    DeleteDialog(
                        title = "Delete Note",
                        message = { Text("Are you sure you want to delete this note?") },
                        onConfirm = {
                            viewModel.deleteNote(note.id)
                            showDeleteNoteDialog = !showDeleteNoteDialog
                        },
                        onDismiss = { showDeleteNoteDialog = !showDeleteNoteDialog }
                    )
                }
            }
            if (showDeleteWaterDialog) {
                waterToDelete?.let { water ->
                    DeleteDialog(
                        title = "Delete Water Conditions",
                        message = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Are you sure you want to delete these water conditions?")
                                Text("This cannot be undone.")
                                if ((summary.fishCaught > 0) || (summary.fishKept > 0)) {
                                    Text("You have fish associated with these water conditions. Deleting it will remove that association.")
                                } else {
                                    Text("No fish are currently associated with these water conditions.")
                                }
                            }
                        },
                        onConfirm = {
                            viewModel.deleteWater(water.water.id)
                            showDeleteWaterDialog = !showDeleteWaterDialog
                        },
                        onDismiss = { showDeleteWaterDialog = !showDeleteWaterDialog }
                    )
                }
            }
            if (showDeleteWeatherDialog) {
                weatherToDelete?.let { item ->
                    DeleteDialog(
                        title = "Delete Weather Conditions",
                        message = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Are you sure you want to delete these weather conditions?")
                                Text("This cannot be undone.")
                                if ((summary.fishCaught > 0) || (summary.fishKept > 0)) {
                                    Text("You have fish associated with these weather conditions. Deleting it will remove that association.")
                                } else {
                                    Text("No fish are currently associated with these weather conditions.")
                                }
                            }
                        },
                        onConfirm = {
                            viewModel.deleteWeather(item.weather.id)
                            showDeleteWeatherDialog = !showDeleteWeatherDialog
                        },
                        onDismiss = { showDeleteWeatherDialog = !showDeleteWeatherDialog }
                    )
                }
            }

            if (showDeleteTripDialog) {
                DeleteDialog(
                    title = "Delete Trip",
                    message = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if ((summary.fishCaught > 0) || (summary.eventCount > 0)) {
                                Text("There ${if (summary.fishCaught == 1) "is" else "are"} currently ${summary.fishCaught} fish associated with this trip.")
                                Text("There ${if (summary.eventCount == 1) "is" else "are"} currently ${summary.eventCount} ${if (summary.eventCount == 1) "event" else "events"} associated with this trip.")
                                Text("Deleting this trip will delete all fish and events associated with it.")
                                Text("Are you sure you want to proceed?")
                            } else {
                                Text("Are you sure you want to delete this trip?")
                                Text("No fish or events are currently associated with this trip.")
                            }
                        }
                    },
                    onConfirm = {
                        viewModel.deleteTrip()
                        showDeleteTripDialog = !showDeleteTripDialog
                        navigateBack()
                    },
                    onDismiss = { showDeleteTripDialog = !showDeleteTripDialog }
                )
            }

            if (showEditLimitDialog) {
                limitToEdit?.let { limit ->
                    LimitDialog(
                        limitToEdit = limit,
                        maxLength = appSettings.length.maxLimitNameLength,
                        maxSpeciesLength = appSettings.length.maxSpeciesNameLength,
                        useImperial = appSettings.display.useImperialUnits,
                        species = allSpecies,
                        speciesThumbnailProvider = { species, size ->
                            val thumbnailFlow = remember(species.id) {
                                viewModel.getSpeciesThumbnail(species.id)
                            }

                            val thumbnail by thumbnailFlow.collectAsState(initial = null)

                            ThumbnailBox(
                                thumbnail = thumbnail,
                                imageVector = AppIcons.Default.LeapingFishWithFins,
                                modifier = Modifier.size(size)
                            )
                        },
                        onAddSpecies = { name ->
                            viewModel.addSpecies(Species(name = name)) {}
                        },
                        onConfirm = { limit ->
                            viewModel.addLimit(limit) { success ->
                                if (success) {
                                    showEditLimitDialog = !showEditLimitDialog
                                }
                            }
                        },
                        onDismiss = { showEditLimitDialog = !showEditLimitDialog }
                    )
                }
            }
            if (showEditNoteDialog) {
                noteToEdit?.let { note ->
                    EditNoteDialog(
                        content = note.content,
                        onDismiss = {
                            showEditNoteDialog = !showEditNoteDialog
                        },
                        onConfirm = { content ->
                            viewModel.addNote(note.id, content)
                            showEditNoteDialog = !showEditNoteDialog
                        }
                    )
                }
            }
            if (showEditWaterDialog) {
                waterToEdit?.let { water ->
                    WaterDialog(
                        initialTemp = water.temperature,
                        initialDepth = water.depth,
                        initialClarity = water.clarityId,
                        pendingClarity = viewModel.pendingWaterClarityId,
                        allClarity = allWaterClarity,
                        useImperial = appSettings.display.useImperialUnits,
                        title = "Edit Water Conditions",
                        thumbnailProvider = { clarity ->
                            val thumbnailFlow = remember(clarity.id) {
                                viewModel.getWaterClarityThumbnail(clarity.id)
                            }
                            val thumbnail by thumbnailFlow.collectAsState(initial = null)

                            ThumbnailBox(
                                thumbnail = thumbnail,
                                imageVector = AppIcons.Default.WaterSet,
                                modifier = Modifier.size(48.dp)
                            )
                        },
                        onToggleImperialUnits = { viewModel.toggleImperialUnits() },
                        onDismiss = {
                            viewModel.onPendingWaterClarityId(null)
                            showEditWaterDialog = !showEditWaterDialog
                        },
                        onConfirm = { temp, depth, clarity ->
                            viewModel.updateWater(
                                water.copy(
                                    temperature = temp,
                                    depth = depth,
                                    clarityId = clarity?.id
                                )
                            )
                            viewModel.onPendingWaterClarityId(null)
                            showEditWaterDialog = !showEditWaterDialog
                        },
                        onAddWaterClarity = { showAddWaterClarityDialog = true }
                    )
                }
            }
            if (showEditWeatherDialog) {
                weatherToEdit?.let { item ->
                    WeatherDialog(
                        initialTemp = item.temperature,
                        initialSkyCondition = item.skyConditionId,
                        initialWindDirection = item.windDirection,
                        initialWindSpeed = item.windSpeed,
                        initialAtmosphericPressure = item.atmosphericPressure,
                        initialAirVisibility = item.airVisibility,
                        initialAirHumidity = item.airHumidity,
                        pendingSkyCondition = viewModel.pendingSkyConditionId,
                        allSkyConditions = allSkyConditions,
                        useImperial = appSettings.display.useImperialUnits,
                        title = "Edit Weather Conditions",
                        thumbnailProvider = { sky ->
                            val thumbnailFlow = remember(sky.id) {
                                viewModel.getSkyConditionThumbnail(sky.id)
                            }
                            val thumbnail by thumbnailFlow.collectAsState(initial = null)

                            ThumbnailBox(
                                thumbnail = thumbnail,
                                imageVector = AppIcons.Default.WeatherSet,
                                modifier = Modifier.size(48.dp)
                            )
                        },
                        onToggleImperialUnits = { viewModel.toggleImperialUnits() },
                        onDismiss = {
                            viewModel.onPendingSkyConditionId(null)
                            showEditWeatherDialog = !showEditWeatherDialog
                        },
                        onConfirm = { temp, skyCondition, windDirection, windSpeed, atmosphericPressure, airVisibility, airHumidity ->
                            viewModel.updateWeather(
                                item.copy(
                                    temperature = temp,
                                    skyConditionId = skyCondition,
                                    windDirection = windDirection,
                                    windSpeed = windSpeed,
                                    atmosphericPressure = atmosphericPressure,
                                    airVisibility = airVisibility,
                                    airHumidity = airHumidity
                                )
                            )
                            viewModel.onPendingSkyConditionId(null)
                            showEditWeatherDialog = !showEditWeatherDialog
                        },
                        onAddSkyCondition = { showAddSkyConditionDialog = true }
                    )
                }
            }

            if (showBodyOfWaterSelection) {
                BodyOfWaterSelection(
                    items = allBodiesOfWater,
                    selectedItems = details.bodiesOfWater,
                    onSelected = { selectedBodyOfWater ->
                        viewModel.addTripBodyOfWater(tripId, selectedBodyOfWater.id)
                    },
                    onUnselected = { selectedBodyOfWater ->
                        bodyOfWaterToDelete = selectedBodyOfWater
                        showDeleteBodyOfWaterDialog = true
                    },
                    onAdd = {
                        showAddBodyOfWaterDialog = true
                    },
                    onDone = { showBodyOfWaterSelection = !showBodyOfWaterSelection },
                    usageMap = bodyOfWaterUsageMap,
                    maxUsage = details.events.size,
                    thumbnailProvider = { bodyOfWater ->
                        val thumbnailFlow = remember(bodyOfWater.id) {
                            viewModel.getBodyOfWaterThumbnail(bodyOfWater.id)
                        }

                        val thumbnail by thumbnailFlow.collectAsState(initial = null)

                        ThumbnailBox(
                            thumbnail = thumbnail,
                            imageVector = AppIcons.Default.BodyOfWater,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                )
            }
            if (showFishermanSelection) {
                FishermanSelection(
                    items = sortedFishermen,
                    selectedItems = details.fishermen,
                    onSelected = { fisherman ->
                        viewModel.addTripFisherman(fishermanId = fisherman.id, null)
                    },
                    onUnselected = { fisherman ->
                        fishermanToDelete = fisherman
                        showDeleteFishermanDialog = true
                    },
                    onAdd = {
                        showAddFishermanDialog = true
                    },
                    onDone = { showFishermanSelection = !showFishermanSelection },
                    usageMap = fishermanUsageMap,
                    maxUsage = details.events.size,
                    thumbnailProvider = { fisherman ->
                        val thumbnailFlow = remember(fisherman.id) {
                            viewModel.getFishermanThumbnail(fisherman.id)
                        }

                        val thumbnail by thumbnailFlow.collectAsState(initial = null)

                        ThumbnailBox(
                            thumbnail = thumbnail,
                            imageVector = AppIcons.Default.Fisherman,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                )
            }
            if (showLimitSelection) {
                LimitSelection(
                    items = sortedLimits,
                    selectedItems = limitSummaries,
                    useImperial = appSettings.display.useImperialUnits,
                    speciesThumbnailProvider = { species ->
                        val thumbnailFlow = remember(species.id) {
                            viewModel.getSpeciesThumbnail(species.id)
                        }

                        val thumbnail by thumbnailFlow.collectAsState(initial = null)

                        ThumbnailBox(
                            thumbnail = thumbnail,
                            imageVector = AppIcons.Default.LeapingFishWithFins,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onSelected = { selected ->
                        viewModel.addLimitToTrip(selected)
                    },
                    onUnselected = { unselected ->
                        limitToDelete = unselected
                        showDeleteLimitDialog = true
                    },
                    onAdd = {
                        showAddLimitDialog = true
                    },
                    onDone = { showLimitSelection = !showLimitSelection },
                    usageMap = limitUsageMap,
                    maxUsage = details.events.size
                )
            }
            if (showSpeciesSelection) {
                SpeciesSelection(
                    items = allSpecies,
                    selectedItems = details.targetSpecies,
                    onSelected = { selectedSpecies ->
                        viewModel.addTripTargetSpecies(tripId, selectedSpecies.id)
                    },
                    onUnselected = { selectedSpecies ->
                        speciesToDelete = selectedSpecies
                        showDeleteSpeciesDialog = true
                    },
                    onAdd = {
                        showAddSpeciesDialog = true
                    },
                    onDone = { showSpeciesSelection = !showSpeciesSelection },
                    usageMap = speciesUsageMap,
                    maxUsage = details.events.size,
                    thumbnailProvider = { species ->
                        val thumbnailFlow = remember(species.id) {
                            viewModel.getSpeciesThumbnail(species.id)
                        }

                        val thumbnail by thumbnailFlow.collectAsState(initial = null)

                        ThumbnailBox(
                            thumbnail = thumbnail,
                            imageVector = AppIcons.Default.TargetFish,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                )
            }

            if (showNotesDialog) {
                NotesDialog(
                    notes = sortedNotes,
                    onDismiss = { showNotesDialog = !showNotesDialog },
                    onAddNote = { noteId, content ->
                        viewModel.addNote(noteId, content)
                    },
                    onDeleteNote = { noteId ->
                        viewModel.deleteNote(noteId)
                    }
                )
            }
            if (showEditTripDialog) {
                val eventStart = details.events.minOfOrNull { it.event.startTime }
                val eventEnd = details.events.maxOfOrNull { it.event.endTime }
                EditTripDialog(
                    item = details.trip,
                    eventStart = eventStart,
                    eventEnd = eventEnd,
                    maxLength = appSettings.length.maxTripNameLength,
                    onDismiss = { showEditTripDialog = !showEditTripDialog },
                    onConfirm = { confirmedItem ->
                        viewModel.saveTrip(confirmedItem)
                        showEditTripDialog = !showEditTripDialog
                    }
                )
            }

            // These aren't really 'delete' dialogs.  They are 'unselect/remove'
            if (showDeleteBodyOfWaterDialog) {
                bodyOfWaterToDelete?.let { bodyOfWater ->
                    val summary = bodyOfWaterSummaries.find { it.bodyOfWater.id == bodyOfWater.id }
                    summary?.fishCaught?.let { fishCaught ->
                        DeleteDialog(
                            title = "Remove Body of Water",
                            message = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (fishCaught > 0) {
                                        Text("There ${if (fishCaught == 1) "is" else "are"} currently $fishCaught fish associated with this body of water for this trip.")
                                        Text("Removing this body of water will not affect those fish.  It will only affect entry of future catches.")
                                        Text("Are you sure you want to proceed?")

                                    } else {
                                        Text("Are you sure you want to remove this body of water?")
                                        Text("No fish are currently associated with this body of water for this trip.")
                                    }
                                }
                            },
                            confirmButtonText = "Remove",
                            onConfirm = {
                                viewModel.removeTripBodyOfWater(
                                    tripId,
                                    bodyOfWater.id
                                )
                                showDeleteBodyOfWaterDialog = !showDeleteBodyOfWaterDialog
                            },
                            onDismiss = { showDeleteBodyOfWaterDialog = !showDeleteBodyOfWaterDialog }
                        )
                    }
                }
            }
            if (showDeleteFishermanDialog) {
                fishermanToDelete?.let { fisherman ->
                    val summary = fishermanSummaries.find { it.fisherman.id == fisherman.id }
                    summary?.fishCaught?.let { fishCaught ->
                        DeleteDialog(
                            title = "Remove Fisherman",
                            message = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (fishCaught > 0) {
                                        Text("There ${if (fishCaught == 1) "is" else "are"} currently $fishCaught fish associated with this fisherman for this trip.")
                                        Text("Removing this fisherman will not affect those fish.  It will only affect entry of future catches.")
                                        Text("Are you sure you want to proceed?")

                                    } else {
                                        Text("Are you sure you want to remove this fisherman?")
                                        Text("No fish are currently associated with this fisherman for this trip.")
                                    }
                                }
                            },
                            confirmButtonText = "Remove",
                            onConfirm = {
                                viewModel.removeTripFisherman(fisherman.id)
                                showDeleteFishermanDialog = !showDeleteFishermanDialog
                            },
                            onDismiss = { showDeleteFishermanDialog = !showDeleteFishermanDialog }
                        )
                    }
                }
            }
            if (showDeleteLimitDialog) {
                limitToDelete?.let { limit ->
                    DeleteDialog(
                        title = "Remove Limit",
                        message = { Text("Are you sure you want to remove this limit?") },
                        confirmButtonText = "Remove",
                        onConfirm = {
                            viewModel.removeLimitFromTrip(limit)
                            showDeleteLimitDialog = !showDeleteLimitDialog
                        },
                        onDismiss = { showDeleteLimitDialog = !showDeleteLimitDialog }
                    )
                }
            }
            if (showDeleteSpeciesDialog) {
                speciesToDelete?.let { species ->
                    val summary = targetSpeciesSummaries.find { it.species.id == species.id }
                    summary?.fishCaught?.let { fishCaught ->
                        DeleteDialog(
                            title = "Remove Species",
                            message = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (fishCaught > 0) {
                                        Text("There ${if (fishCaught == 1) "is" else "are"} currently $fishCaught fish associated with this species for this trip.")
                                        Text("Removing this species will not affect those fish.  It will only affect entry of future catches.")
                                        Text("Are you sure you want to proceed?")
                                    } else {
                                        Text("Are you sure you want to remove this species?")
                                        Text("No fish are currently associated with this species for this trip.")
                                    }
                                }
                            },
                            confirmButtonText = "Remove",
                            onConfirm = {
                                viewModel.removeTripTargetSpecies(
                                    tripId,
                                    species.id
                                )
                                showDeleteSpeciesDialog = !showDeleteSpeciesDialog
                            },
                            onDismiss = { showDeleteSpeciesDialog = !showDeleteSpeciesDialog }
                        )
                    }
                }
            }

            if (showSelectTackleBoxDialog) {
                selectedFisherman?.let { fisherman ->
                    GeneralDialog(
                        title = "Update Event Tackle Boxes",
                        message = "Do you want to update all the events to have the same tackle box assignment?",
                        onDismiss = {
                            viewModel.updateTripFisherman(
                                fisherman.id,
                                selectedTackleBox,
                                false
                            )
                            showSelectTackleBoxDialog = !showSelectTackleBoxDialog
                        },
                        onConfirm = {
                            viewModel.updateTripFisherman(
                                fisherman.id,
                                selectedTackleBox,
                                true
                            )
                            showSelectTackleBoxDialog = !showSelectTackleBoxDialog
                        },
                        confirmButtonText = "Yes",
                        dismissButtonText = "No"
                    )
                }
            }
        }
    }

    if (showAddBodyOfWaterDialog) {
        NewBodyOfWaterDialog(
            maxLength = appSettings.length.maxBodyOfWaterNameLength,
            onDismiss = { showAddBodyOfWaterDialog = !showAddBodyOfWaterDialog },
            onConfirm = { name ->
                viewModel.addTripBodyOfWater(tripId, BodyOfWater(name = name)) {
                    showAddBodyOfWaterDialog = !showAddBodyOfWaterDialog
                }
            }
        )
    }
    if (showAddFishermanDialog) {
        NewFishermanDialog(
            maxLength = appSettings.length.maxFishermanNameLength,
            onDismiss = { showAddFishermanDialog = !showAddFishermanDialog },
            onAdd = { first, last, nick ->
                val fisherman = Fisherman(
                    firstName = first.trim(),
                    lastName = last.trim(),
                    nickname = nick.trim()
                )
                viewModel.addFisherman(fisherman) {
                    showAddFishermanDialog = !showAddFishermanDialog
                    viewModel.addTripFisherman(fishermanId = fisherman.id, null)
                }
            }
        )
    }
    if (showAddLimitDialog) {
        LimitDialog(
            maxLength = appSettings.length.maxLimitNameLength,
            maxSpeciesLength = appSettings.length.maxSpeciesNameLength,
            useImperial = appSettings.display.useImperialUnits,
            species = allSpecies,
            speciesThumbnailProvider = { species, size ->
                val thumbnailFlow = remember(species.id) {
                    viewModel.getSpeciesThumbnail(species.id)
                }

                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                ThumbnailBox(
                    thumbnail = thumbnail,
                    imageVector = AppIcons.Default.LeapingFishWithFins,
                    modifier = Modifier.size(size)
                )
            },
            onAddSpecies = { name ->
                viewModel.addSpecies(Species(name = name)) {}
            },
            onConfirm = { limit ->
                viewModel.addLimit(limit)  { success ->
                    if (success) {
                        showAddLimitDialog = !showAddLimitDialog
                    }
                }
            },
            onDismiss = { showAddLimitDialog = !showAddLimitDialog }
        )
    }
    if (showAddNoteDialog) {
        NewNoteDialog(
            onDismiss = {
                showAddNoteDialog = !showAddNoteDialog
            },
            onConfirm = { content ->
                viewModel.addNote(null, content)
                showAddNoteDialog = !showAddNoteDialog
            }
        )
    }
    if (showAddSkyConditionDialog) {
        NewSkyConditionDialog(
            maxLength = appSettings.length.maxSkyConditionNameLength,
            onDismiss = {
                showAddSkyConditionDialog = !showAddSkyConditionDialog
            },
            onConfirm = { name ->
                val newSkyCondition = SkyCondition(name = name)
                viewModel.addSkyCondition(newSkyCondition) {
                    viewModel.onPendingSkyConditionId(newSkyCondition.id)
                    showAddSkyConditionDialog = !showAddSkyConditionDialog
                }
            }
        )
    }
    if (showAddSpeciesDialog) {
        NewSpeciesDialog(
            maxLength = appSettings.length.maxSpeciesNameLength,
            onDismiss = {
                showAddSpeciesDialog = !showAddSpeciesDialog
            },
            onConfirm = { name ->
                viewModel.addTripTargetSpecies(tripId, Species(name = name)) {
                    showAddSpeciesDialog = !showAddSpeciesDialog
                }
            }
        )
    }
    if (showAddTackleBoxDialog) {
        selectedFisherman?.let { selectedFisherman ->
            NewTackleBox(
                fishermanId = selectedFisherman.id,
                maxLength = appSettings.length.maxTackleBoxNameLength,
                onDismiss = { showAddTackleBoxDialog = !showAddTackleBoxDialog },
                onConfirm = { item ->
                    viewModel.createAndAssignTackleBox(item) {
                        showAddTackleBoxDialog = !showAddTackleBoxDialog
                    }
                }
            )
        }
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

    if (showSmartTackleBoxPrompt) {
        AlertDialog(
            onDismissRequest = {
                viewModel.onDismissSmartTackleBoxPrompt(TackleBoxStatus.PENDING, false)
            },
            title = {
                Text("Convert to <Smart Tackle Boxes>?")
            },
            text = {
                Column {
                    Text("""This trip has ended.  
                        |
                        |Would you like to convert your assigned tackle boxes to <Smart Tackle Boxes> for cleaner catch analytics?
                        |
                        |This will also help streamline your tackle box management.""".trimMargin())
                    Spacer(modifier = Modifier.height(12.5.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                includeEventsCheckbox = !includeEventsCheckbox
                            }
                    ) {
                        Checkbox(
                            checked = includeEventsCheckbox,
                            onCheckedChange = { includeEventsCheckbox = it }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Include events in conversion")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onConfirmTackleBoxConversion(includeEventsCheckbox)
                    }
                ) {
                    Text(text = "Yes")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        viewModel.onDismissSmartTackleBoxPrompt(
                            TackleBoxStatus.ASSIGNED,
                            includeEventsCheckbox
                        )
                    }
                ) {
                    Text("No")
                }
            }
        )
    }

    if (showAddBodyOfWaterToUpdate) {
        bodyOfWaterToUpdateAll?.let { bodyOfWater ->
            GeneralDialog(
                title = "Update Catches",
                message = "Do you want to update all the fish caught for this trip to use the body of water '${bodyOfWater.name}'?",
                onDismiss = { showAddBodyOfWaterToUpdate = !showAddBodyOfWaterToUpdate },
                onConfirm = {
                    scope.launch {
                        viewModel.updateBodyOfWaterForTrip(
                            newBodyOfWaterId = bodyOfWater.id,
                            tripId = tripId
                        )
                        Toast.makeText(
                            context,
                            "Catches updated to ${bodyOfWater.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                        showAddBodyOfWaterToUpdate = !showAddBodyOfWaterToUpdate
                    }
                },
                confirmButtonText = "Yes",
                dismissButtonText = "No"
            )
        }
    }
}