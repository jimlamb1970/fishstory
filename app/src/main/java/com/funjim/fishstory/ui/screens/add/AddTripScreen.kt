package com.funjim.fishstory.ui.screens.add

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.BodyOfWater
import com.funjim.fishstory.model.Fisherman
import com.funjim.fishstory.model.Species
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.DateTimePickerButton
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.crud.NewFishermanDialog
import com.funjim.fishstory.ui.crud.NewSpeciesDialog
import com.funjim.fishstory.ui.utils.getOnMainColor
import com.funjim.fishstory.ui.utils.rememberLocationPickerState
import com.funjim.fishstory.ui.selection.BodyOfWaterSelection
import com.funjim.fishstory.ui.selection.FishermanSelection
import com.funjim.fishstory.ui.selection.SpeciesSelection
import com.funjim.fishstory.viewmodels.AddTripViewModel
import kotlinx.coroutines.launch
import kotlin.collections.minus
import kotlin.collections.plus
import androidx.core.net.toUri
import com.funjim.fishstory.model.BodyOfWaterSummary
import com.funjim.fishstory.model.FishermanSummary
import com.funjim.fishstory.model.SpeciesSummary
import com.funjim.fishstory.model.TackleBox
import com.funjim.fishstory.ui.crud.NewBodyOfWaterDialog
import com.funjim.fishstory.ui.crud.NewTackleBox
import com.funjim.fishstory.ui.sections.BodyOfWaterSummarySection
import com.funjim.fishstory.ui.sections.FishermanSummarySection
import com.funjim.fishstory.ui.sections.SpeciesSummarySection
import com.funjim.fishstory.ui.utils.CategoryChipConfig
import com.funjim.fishstory.ui.utils.CategoryRow
import com.funjim.fishstory.ui.utils.CategoryType
import com.funjim.fishstory.ui.utils.DurationStepperField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// ---------------------------------------------------------------------------
// AddTripScreen
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTripScreen(
    viewModel: AddTripViewModel,
    navigateToAddLures: (TackleBox) -> Unit,
    navigateToAddEvent: ((tripId: String) -> Unit),
    navigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackBarHostState = rememberCoroutineScope().let { remember { SnackbarHostState() } }

    val hasLocationPermission by viewModel.hasLocationPermission.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val tripDraft by viewModel.tripDraft.collectAsStateWithLifecycle()

    var showBodyOfWaterSelection by remember { mutableStateOf(false) }
    val allBodiesOfWater by viewModel.allBodiesOfWater.collectAsStateWithLifecycle()
    val bodiesOfWater by viewModel.tripBodiesOfWater.collectAsStateWithLifecycle()
    var addNewBodyOfWater by remember { mutableStateOf(false) }

    var showSpeciesSelection by remember { mutableStateOf(false) }
    val allSpecies by viewModel.allSpecies.collectAsStateWithLifecycle()
    val targetSpecies by viewModel.tripTargetSpecies.collectAsStateWithLifecycle()
    var addNewSpecies by remember { mutableStateOf(false) }

    var showFishermanSelection by remember { mutableStateOf(false) }
    val tripFishermen by viewModel.tripFishermen.collectAsStateWithLifecycle()
    val allFishermen by viewModel.allFishermen.collectAsStateWithLifecycle()
    var addNewFisherman by remember { mutableStateOf(false) }

    var showAddTackleBoxDialog by remember { mutableStateOf(false) }
    var selectedFisherman by remember { mutableStateOf<Fisherman?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val tripTackleBoxMap by viewModel.tripTackleBoxMap.collectAsState()

    var menuExpanded by remember { mutableStateOf(false) }

    var showSaveDialog by remember { mutableStateOf(false) }

    // Location pickers
    val deviceLocation by viewModel.deviceLocation.collectAsStateWithLifecycle()

    val locationPicker = rememberLocationPickerState(
        deviceLocation = deviceLocation?.let { it.latitude to it.longitude },
        existingLat = tripDraft.latitude,
        existingLng = tripDraft.longitude,
        onFetchLocation = {
            scope.launch { viewModel.fetchDeviceLocationOnce() }
        },
        onLocationConfirmed = { lat, lng ->
            viewModel.updateTripDraft { it.copy(latitude = lat, longitude = lng) }
        }
    )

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

    fun cancelAndExit() {
        navigateBack()
    }

    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val categoryConfigs = remember(
        allBodiesOfWater,
        bodiesOfWater,
        allFishermen,
        tripFishermen,
        allSpecies,
        targetSpecies
    ) {
        listOf(
            CategoryChipConfig(
                category = CategoryType.BODIES_OF_WATER,
                icon = { Icon(
                    AppIcons.Default.BodyOfWater,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                ) },
                count = bodiesOfWater.size
            ),
            CategoryChipConfig(
                category = CategoryType.FISHERMEN,
                icon = { Icon(
                    AppIcons.Default.Fisherman,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                ) },
                count = tripFishermen.size
            ),
            CategoryChipConfig(
                category = CategoryType.TARGET_SPECIES,
                icon = { Icon(
                    AppIcons.Default.TargetFish,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                ) },
                count = targetSpecies.size
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("New Trip")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = {
                        cancelAndExit()
                    }) {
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
                        else -> {}
                    }
                    IconButton(
                        onClick = { showSaveDialog = true },
                        enabled = tripDraft.name.isNotBlank() && tripFishermen.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = AppIcons.Default.Save,
                            contentDescription = "Save Trip",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    val hasLocation = tripDraft.latitude != null
                    Box(modifier = Modifier.size(32.dp)) {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "More"
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }) {
                            if (hasLocationPermission) {
                                DropdownMenuItem(
                                    text = { Text("Use Current Location") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.MyLocation,
                                            null
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        scope.launch {
                                            viewModel.fetchLocation()?.let { loc ->
                                                viewModel.updateTripDraft {
                                                    it.copy(
                                                        latitude = loc.latitude,
                                                        longitude = loc.longitude
                                                    )
                                                }
                                            } ?: Toast.makeText(
                                                context,
                                                "Could not get location",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Select on Map") },
                                leadingIcon = {
                                    Icon(Icons.Default.Map, null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    locationPicker.openPicker()
                                }
                            )
                            if (hasLocation) {
                                DropdownMenuItem(
                                    text = { Text("Clear Location") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.LocationOff,
                                            null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.updateTripDraft {
                                            it.copy(
                                                latitude = null,
                                                longitude = null
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                        .fillMaxWidth()
                ) {
                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = tripDraft.name.isNotBlank() && tripFishermen.isNotEmpty()
                    ) {
                        Text("Save")
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Trip Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    val displayLat = tripDraft.latitude
                    val displayLng = tripDraft.longitude
                    val hasLocation = displayLat != null && displayLng != null

                    if (hasLocation) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "View on map",
                            tint = getOnMainColor(),
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    val mapUri =
                                        "https://www.google.com/maps/search/?api=1&query=${displayLat},${displayLng}".toUri()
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
                }
            }

            item {
                OutlinedTextField(
                    value = tripDraft.name,
                    onValueChange = { newName ->
                        if (newName.trimStart().length <= appSettings.length.maxTripNameLength) {
                            viewModel.updateTripDraft {
                                tripDraft.copy(name = newName.trimStart())
                            }
                        }
                    },
                    label = { Text("Trip Name") },
                    singleLine = true,
                    supportingText = {
                        Text(
                            text = "${tripDraft.name.length} / ${appSettings.length.maxTripNameLength}",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Start",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.width(48.dp)
                    )
                    DateTimePickerButton(
                        label = "start",
                        millis = tripDraft.startDate,
                        modifier = Modifier.weight(1f)
                    ) { newStartTime ->
                        val currentDuration = (tripDraft.endDate - tripDraft.startDate).coerceAtLeast(0L)
                        viewModel.updateTripDraft {
                            it.copy(
                                startDate = newStartTime,
                                endDate = newStartTime + currentDuration
                            )
                        }
                    }
                }
            }

            item {
                DurationStepperField(
                    label = "Duration",
                    totalMillis = (tripDraft.endDate - tripDraft.startDate).coerceAtLeast(0L),
                    onMillisChanged = { newDurationMillis ->
                        viewModel.updateTripDraft {
                            it.copy(endDate = it.startDate + newDurationMillis)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    maxMillis = 1000L * 60 * 60 * 24 * 365
                )
            }

            item {
                val dateTimeFormatter = remember {
                    SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "End",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = dateTimeFormatter.format(Date(tripDraft.endDate)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { HorizontalDivider() }

            item {
                CategoryRow(
                    categories = categoryConfigs,
                    selectedCategory = selectedCategory,
                    onCategorySelected = viewModel::onCategorySelected,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                )
            }

            item { HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp)) }

            item {
                Crossfade(
                    targetState = selectedCategory,
                    label = "CategoryTransition",
                    modifier = Modifier.fillMaxWidth()
                ) { category ->
                    when (category) {
                        CategoryType.BODIES_OF_WATER -> {
                            val bowSummaries: List<BodyOfWaterSummary> = bodiesOfWater.map { bow ->
                                BodyOfWaterSummary(bodyOfWater = bow)
                            }.sortedBy { it.bodyOfWater.name.lowercase() }

                            BodyOfWaterSummarySection(
                                list = bowSummaries,
                                verbose = false,
                                showHelp = appSettings.display.showHelp,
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
                                onDelete = { bodyOfWater ->
                                    viewModel.updateTripBodiesOfWater(bodiesOfWater - bodyOfWater)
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

                        CategoryType.FISHERMEN -> {
                            val fishermanSummaries: List<FishermanSummary> = tripFishermen.map { fisherman ->
                                FishermanSummary(fisherman = fisherman)
                            }.sortedBy { it.fisherman.fullName }

                            Column {
                                FishermanSummarySection(
                                    list = fishermanSummaries,
                                    verbose = false,
                                    showHelp = appSettings.display.showHelp,
                                    emptyText = "No fishermen selected.",
                                    helpText = """At least one participant must be added to this trip.
Logging catches will be restricted to the selected fishermen. You can assign a tackle box to each fisherman to filter available lures, or leave it unassigned to make all lures accessible.""",
                                    thumbnailFlow = { fisherman ->
                                        viewModel.getFishermanThumbnail(fisherman.id)
                                    },
                                    photosFlow = { fisherman ->
                                        viewModel.getFishermanPhotos(fisherman.id)
                                    },
                                    tackleBoxSelections = tripTackleBoxMap,
                                    getTackleBoxesForFisherman = { fishermanId ->
                                        viewModel.getTackleBoxesForFisherman(fishermanId)
                                            .collectAsState(initial = emptyList()).value
                                    },
                                    getTackleBoxSummary = { fishermanId ->
                                        viewModel.getTackleBoxSummary(fishermanId, tripTackleBoxMap[fishermanId])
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
                                    onDelete = { fisherman ->
                                        viewModel.updateTripFishermen(tripFishermen - fisherman)
                                        viewModel.updateTripTackleBoxMap(tripTackleBoxMap - fisherman.id)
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
                                        viewModel.updateTripTackleBoxMap(
                                            tripTackleBoxMap + (fisherman.id to tackleBoxId)
                                        )
                                    },
                                    onToggleHelp = { viewModel.toggleHelp() }
                                )
                            }
                        }

                        CategoryType.TARGET_SPECIES -> {
                            val speciesSummaries: List<SpeciesSummary> = targetSpecies.map { species ->
                                SpeciesSummary(species = species)
                            }.sortedBy { it.species.name.lowercase() }

                            SpeciesSummarySection(
                                items = speciesSummaries,
                                verbose = false,
                                showHelp = appSettings.display.showHelp,
                                emptyText = "No target species selected.",
                                helpText = """Target species are what you're actively fishing for. 
Selecting them places those species at the top of the list when logging catches for quicker entry.""",
                                thumbnailFlow = { species ->
                                    viewModel.getSpeciesThumbnail(species.id)
                                },
                                onAdd = { showSpeciesSelection = true },
                                onClearThumbnail = { species ->
                                    viewModel.deleteSpeciesThumbnail(species.id)
                                },
                                onClick = { /* Do nothing */ },
                                onDelete = { species ->
                                    viewModel.updateTripTargetSpecies(targetSpecies - species)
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

                        else -> {}
                    }
                }
            }
        }
    }

    if (addNewBodyOfWater) {
        NewBodyOfWaterDialog(
            maxLength = appSettings.length.maxBodyOfWaterNameLength,
            onDismiss = { addNewBodyOfWater = !addNewBodyOfWater },
            onConfirm = { name ->
                viewModel.updateTripBodiesOfWater(BodyOfWater(name = name)) {
                    addNewBodyOfWater = !addNewBodyOfWater
                }
            }
        )
    }
    if (addNewFisherman) {
        NewFishermanDialog(
            maxLength = appSettings.length.maxFishermanNameLength,
            onDismiss = { addNewFisherman = !addNewFisherman },
            onAdd = { firstName, lastName, nickname ->
                viewModel.updateTripFishermen(Fisherman(
                    firstName = firstName,
                    lastName = lastName,
                    nickname = nickname)) {
                    addNewFisherman = !addNewFisherman
                }
            }
        )
    }
    if (addNewSpecies) {
        NewSpeciesDialog(
            maxLength = appSettings.length.maxSpeciesNameLength,
            onDismiss = { addNewSpecies = !addNewSpecies },
            onConfirm = { name ->
                viewModel.updateTripTargetSpecies(Species(name = name)) {
                    addNewSpecies = !addNewSpecies
                }
            }
        )
    }

    if (showBodyOfWaterSelection) {
        BodyOfWaterSelection(
            items = allBodiesOfWater,
            selectedItems = bodiesOfWater,
            onSelected = { selected ->
                viewModel.updateTripBodiesOfWater(bodiesOfWater + selected)
            },
            onUnselected = { unselected ->
                viewModel.updateTripBodiesOfWater(bodiesOfWater - unselected)
            },
            onAdd = {
                addNewBodyOfWater = true
            },
            onDone = { showBodyOfWaterSelection = !showBodyOfWaterSelection },
            thumbnailProvider = { item ->
                val thumbnailFlow = remember(item.id) {
                    viewModel.getBodyOfWaterThumbnail(item.id)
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
        val sorted = allFishermen.sortedBy { it.fullName }
        FishermanSelection(
            items = sorted,
            selectedItems = tripFishermen,
            onSelected = { selected->
                viewModel.updateTripFishermen(tripFishermen + selected)
            },
            onUnselected = { unselected ->
                viewModel.updateTripFishermen(tripFishermen - unselected)
            },
            onAdd = {
                addNewFisherman = true
            },
            onDone = { showFishermanSelection = !showFishermanSelection },
            thumbnailProvider = { item ->
                val thumbnailFlow = remember(item.id) {
                    viewModel.getFishermanThumbnail(item.id)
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
    if (showSpeciesSelection) {
        SpeciesSelection(
            items = allSpecies,
            selectedItems = targetSpecies,
            onSelected = { selected ->
                viewModel.updateTripTargetSpecies(targetSpecies + selected)
            },
            onUnselected = { unselected ->
                viewModel.updateTripTargetSpecies(targetSpecies - unselected)
            },
            onAdd = {
                addNewSpecies = true
            },
            onDone = { showSpeciesSelection = !showSpeciesSelection },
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

    if (showSaveDialog) {
        var selectedOption by remember { mutableIntStateOf(0) }

        val options = listOf(
            "I do not want to add events at this time for this trip.",
            "I want to add a single event spanning this entire trip.",
            "I want to manually add events for this trip."
        )

        AlertDialog(
            onDismissRequest = { showSaveDialog = !showSaveDialog },
            title = {
                Text(
                    text = "Save Trip",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = """The trip will be saved.
                            |
                            |Events mark the times you are actively fishing, allowing caught fish to be logged and linked to specific fishing sessions.
                            |
                            |Please select how you would like to handle events for this trip.""".trimMargin(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    options.forEachIndexed { index, optionText ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedOption = index }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = (selectedOption == index),
                                onClick = { selectedOption = index }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveDialog = !showSaveDialog
                        when (selectedOption) {
                            0 -> {
                                viewModel.saveTrip()
                                navigateBack()
                            }
                            1 -> {
                                viewModel.saveTripWithEvent()
                                navigateBack()
                            }
                            2 -> {
                                val tripId = tripDraft.id
                                viewModel.saveTrip()
                                navigateBack()
                                navigateToAddEvent(tripId)
                            }
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = !showSaveDialog }) {
                    Text("Cancel")
                }
            }
        )
    }
    selectedFisherman?.let { selectedFisherman ->
        if (showAddTackleBoxDialog) {
            NewTackleBox(
                fishermanId = selectedFisherman.id,
                maxLength = appSettings.length.maxTackleBoxNameLength,
                onDismiss = { showAddTackleBoxDialog = !showAddTackleBoxDialog },
                onConfirm = { item ->
                    viewModel.createTackleBox(item) { created ->
                        viewModel.updateTripTackleBoxMap(
                            tripTackleBoxMap + (selectedFisherman.id to created.id)
                        )
                        showAddTackleBoxDialog = !showAddTackleBoxDialog
                    }
                }
            )
        }
    }
}
