package com.funjim.fishstory.ui.screens.add

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.funjim.fishstory.ui.utils.DateTimeUtils.toLocalDateTime
import com.funjim.fishstory.ui.utils.DateTimeUtils.updateDate
import com.funjim.fishstory.ui.utils.DateTimeUtils.updateTime
import com.funjim.fishstory.ui.utils.StepperField
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.*

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.Bait
import com.funjim.fishstory.model.BodyOfWater
import com.funjim.fishstory.model.Species
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.PhotoPickerRow
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.utils.inchesToStorage
import com.funjim.fishstory.ui.selection.BaitSelectionField
import com.funjim.fishstory.ui.selection.BodyOfWaterSelectionField
import com.funjim.fishstory.ui.selection.FishermanSelectionField
import com.funjim.fishstory.ui.selection.LureSelectionField
import com.funjim.fishstory.ui.selection.SpeciesSelection
import com.funjim.fishstory.ui.utils.sortLures
import com.funjim.fishstory.ui.utils.toInches
import com.funjim.fishstory.viewmodels.AddFishUiState
import com.funjim.fishstory.viewmodels.AddFishViewModel
import java.time.ZoneOffset
import kotlin.math.floor
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import com.funjim.fishstory.model.FishPhoto
import com.funjim.fishstory.model.FishingMethod
import com.funjim.fishstory.ui.utils.cmToStorage
import com.funjim.fishstory.ui.crud.NewBaitDialog
import com.funjim.fishstory.ui.crud.NewBodyOfWaterDialog
import com.funjim.fishstory.ui.crud.NewFishingMethodDialog
import com.funjim.fishstory.ui.crud.NewSpeciesDialog
import com.funjim.fishstory.ui.selection.FishingMethodSelectionField
import com.funjim.fishstory.ui.utils.toCm
import kotlin.math.abs

fun Long.toUtcMidnight(): Long =
    Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFishScreen(
    viewModel: AddFishViewModel,
    tripId: String,
    eventId: String,
    fishId: String? = null, // Pass null for "Add", pass ID for "Edit"
    navigateToSelectLures: (String, String) -> Unit,
    navigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draftFish by viewModel.draftFish.collectAsStateWithLifecycle()
    val photos by viewModel.fishPhotos.collectAsStateWithLifecycle()

    LaunchedEffect(tripId, eventId, fishId) {
        viewModel.selectTrip(tripId)
        viewModel.selectEvent(eventId)
        viewModel.selectFish(fishId)
    }

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is AddFishUiState.Success && draftFish == null) {
            val startTime = state.event.event.startTime
            val endTime = state.event.event.endTime

            if (fishId != null && state.fish != null) {
                // Edit Mode Initialization
                viewModel.initDraftFish(
                    fish = state.fish.fish,
                    tripId = state.fish.fish.tripId,
                    eventId = state.fish.fish.eventId,
                    holeNumber = state.fish.fish.holeNumber,
                    waterId = state.fish.fish.waterId,
                    weatherId = state.fish.fish.weatherId,
                    photos = state.fish.photos
                )
                viewModel.selectFisherman(state.fish.fish.fishermanId)
                viewModel.selectTackleBox(state.tackleBoxMap[state.fish.fish.fishermanId])
            } else if (fishId == null) {
                // New Fish Mode Initialization
                val waterId = state.event.waterList
                    .maxByOrNull { it.water.timestamp }
                    ?.water
                    ?.id
                val weatherId = state.event.weatherList
                    .maxByOrNull { it.weather.timestamp }
                    ?.weather
                    ?.id

                viewModel.initDraftFish(
                    fish = null,
                    tripId = tripId,
                    eventId = eventId,
                    holeNumber = if (appSettings.fish.showHoleNumber) 1 else null,
                    waterId = waterId,
                    weatherId = weatherId)

                if (state.event.baits.size == 1) {
                    viewModel.updateBait(state.event.baits.first())
                }
                if (state.event.bodiesOfWater.size == 1) {
                    viewModel.updateBodyOfWater(state.event.bodiesOfWater.first())
                }
                if (state.event.fishermen.size == 1) {
                    val fisherman = state.event.fishermen.first()
                    viewModel.updateFisherman(fisherman)
                    viewModel.selectFisherman(fisherman.id)
                    viewModel.selectTackleBox(state.tackleBoxMap[fisherman.id])
                } else {
                    viewModel.selectFisherman(null)
                    viewModel.selectTackleBox(null)
                }
                if (state.event.fishingMethods.size == 1) {
                    viewModel.updateFishingMethod(state.event.fishingMethods.first())
                }

                if (state.event.targetSpecies.size == 1) {
                    viewModel.updateSpecies(state.event.targetSpecies.first())
                }

                val initialTime = System.currentTimeMillis()
                viewModel.updateTimestamp(
                    initialTime,
                    startTime,
                    endTime
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    // Check for both FINE and COARSE location permissions
    val hasLocationPermission = remember {
        context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    val allBaits by viewModel.allBaits.collectAsStateWithLifecycle()
    val allBodiesOfWater by viewModel.allBodiesOfWater.collectAsStateWithLifecycle()
    val allFishingMethods by viewModel.allFishingMethods.collectAsStateWithLifecycle()

    var showAddBaitDialog by remember { mutableStateOf(false) }
    var showAddBodyOfWaterDialog by remember { mutableStateOf(false) }
    var showAddFishingMethodDialog by remember { mutableStateOf(false) }
    var showAddSpeciesDialog by remember { mutableStateOf(false) }

    when (val state = uiState) {
        is AddFishUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is AddFishUiState.Success -> {
            val trip = state.trip
            val event = state.event
            val startTime = event.event.startTime
            val endTime = event.event.endTime

            val timestamp = draftFish?.timestamp ?: System.currentTimeMillis()

            val baits = event.baits.map { it.id }.toSet()
            val bodiesOfWater = event.bodiesOfWater.map { it.id }.toSet()
            val eventFishermen = state.fishermen
            val fishingMethods = event.fishingMethods.map { it.id }.toSet()
            val lures by viewModel.tackleBoxWithLures.collectAsStateWithLifecycle(initialValue = emptyList())
            val speciesList = state.species
            val tackleBoxMap = state.tackleBoxMap

            val baitsSorted = allBaits.sortedByDescending { item ->
                baits.contains(item.id)
            }
            val bodiesOfWaterSorted = allBodiesOfWater.sortedByDescending { item ->
                bodiesOfWater.contains(item.id)
            }
            val fishingMethodsSorted = allFishingMethods.sortedByDescending { item ->
                fishingMethods.contains(item.id)
            }
            val luresSorted by remember(lures) { derivedStateOf{ sortLures(lures) } }

            val selectedBait = remember(draftFish, baitsSorted) {
                baitsSorted.find { it.id == draftFish?.baitId }
            }
            val selectedBodyOfWater = remember(draftFish, bodiesOfWaterSorted) {
                bodiesOfWaterSorted.find { it.id == draftFish?.bodyOfWaterId }
            }
            val selectedFisherman = remember(draftFish, eventFishermen) {
                eventFishermen.find { it.id == draftFish?.fishermanId }
            }
            val selectedFishingMethod = remember(draftFish, fishingMethodsSorted) {
                fishingMethodsSorted.find { it.id == draftFish?.fishingMethodId }
            }
            val selectedLure = remember(draftFish, lures) {
                lures.find { it.lure.id == draftFish?.lureId }
            }
            val selectedSpecies = remember(draftFish, speciesList) {
                speciesList.find { it.id == draftFish?.speciesId }
            }

            val hasChanges by viewModel.hasChanges.collectAsStateWithLifecycle(initialValue = false)

            var showDatePicker by remember { mutableStateOf(false) }
            var showTimePicker by remember { mutableStateOf(false) }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(if (fishId == null) "Add Fish" else "Edit Fish") },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        navigationIcon = {
                            IconButton(onClick = {
                                viewModel.clearDraftFish()
                                navigateBack()
                            }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    draftFish?.let { fish ->
                                        viewModel.saveFish(
                                            fish = fish,
                                            currentPhotos = photos,
                                            onComplete = navigateBack
                                        )
                                    }
                                },
                                enabled = hasChanges
                            ) {
                                Icon(
                                    imageVector = AppIcons.Default.Save,
                                    modifier = Modifier.size(28.dp),
                                    contentDescription = "Save Lure"
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    draftFish?.let { fish ->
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
                                    onClick = {
                                        viewModel.saveFish(
                                            fish = fish,
                                            currentPhotos = photos,
                                            onComplete = navigateBack
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    enabled = hasChanges,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (fishId == null) "Add Fish" else "Update Fish")
                                }
                            }
                        }
                    }
                }
            ) { padding ->
                draftFish?.let { fish ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(8.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // When was the fish caught
                        // Date & Time Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    SimpleDateFormat(
                                        "MMM dd",
                                        LocalLocale.current.platformLocale
                                    ).format(Date(timestamp))
                                )
                            }
                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    SimpleDateFormat(
                                        "hh:mm a",
                                        LocalLocale.current.platformLocale
                                    ).format(Date(timestamp))
                                )
                            }
                        }

                        // What are the characteristics of the fish
                        SpeciesSelection(
                            items = speciesList,
                            selectedItem = selectedSpecies,
                            onSelected = { species -> viewModel.updateSpecies(species) },
                            onAdd = { showAddSpeciesDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            defaultText = "Select Species",
                            thumbnailProvider = { species ->
                                val thumbnailFlow = remember(species.id) {
                                    viewModel.speciesThumbnail(species.id)
                                }

                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.Species,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (appSettings.display.useImperialUnits) {
                                val currentTotalInches = fish.length?.toInches() ?: 0.0
                                val wholeInches = floor(currentTotalInches).toInt().coerceAtLeast(0)
                                val remainingFraction = currentTotalInches - wholeInches

                                FractionalLengthField(
                                    label = "Length (in)",
                                    wholeValue = if (currentTotalInches == 0.0) "" else wholeInches.toString(),
                                    fractionValue = remainingFraction,
                                    onLengthChanged = { newWhole, newFraction ->
                                        val checkedWhole = newWhole.coerceAtLeast(0)
                                        val computedDouble = checkedWhole.toDouble() + newFraction
                                        viewModel.updateLength(computedDouble.inchesToStorage())
                                    },
                                    modifier = Modifier.weight(1f),
                                    wholeWeight = 0.75f
                                )
                            } else {
                                var lengthText by remember(fishId) {
                                    mutableStateOf(
                                        fish.length?.let { storageValue ->
                                            val cm = storageValue.toCm()
                                            if (cm > 0) String.format(Locale.US, "%.2f", cm).trimEnd('0').trimEnd('.') else ""
                                        } ?: ""
                                    )
                                }

                                OutlinedTextField(
                                    value = lengthText,
                                    onValueChange = { input ->
                                        if (input.isEmpty() || input.matches(Regex("""^\d*\.?\d{0,2}$"""))) {
                                            lengthText = input

                                            // Convert safely to Double and then to storage Long
                                            val doubleCm = input.toDoubleOrNull()
                                            viewModel.updateLength(doubleCm?.cmToStorage() ?: 0L)
                                        }
                                    },
                                    label = {
                                        Text("Length (cm)")
                                    },
                                    suffix = { Text("cm") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                            }
                        }
                        CheckBoxWithText(
                            label = "Kept",
                            checked = (fish.keptCount > 0),
                            onCheckedChange = { kept -> viewModel.updateKeptCount(if (kept) 1 else 0) },
                            enabled = true,
                        )

                        // Who caught the fish and with what
                        FishermanSelectionField(
                            items = eventFishermen,
                            selectedItem = selectedFisherman,
                            defaultText = "Select Fisherman",
                            onSelected = { fisherman ->
                                viewModel.updateFisherman(fisherman)
                                viewModel.clearLure()
                                viewModel.selectFisherman(fisherman.id)
                                viewModel.selectTackleBox(tackleBoxMap[fisherman.id])
                            },
                            onClear = {
                                viewModel.clearFisherman()
                                viewModel.clearLure()
                                viewModel.selectFisherman(null)
                                viewModel.selectTackleBox(null)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            thumbnailProvider = { fisherman ->
                                val thumbnailFlow = remember(fisherman.id) {
                                    viewModel.fishermanThumbnail(fisherman.id)
                                }

                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.Fisherman,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        )
                        selectedFisherman?.let { fisherman ->
                            val tackleBoxId = tackleBoxMap[fisherman.id]
                            LureSelectionField(
                                items = luresSorted,
                                selectedItem = selectedLure,
                                onSelected = { lure -> viewModel.updateLure(lure) },
                                onAdd =
                                    if (tackleBoxId != null) {
                                        { navigateToSelectLures(fisherman.id, tackleBoxId) }
                                    }
                                    else
                                        null,
                                onClear = { viewModel.clearLure() },
                                modifier = Modifier.fillMaxWidth(),
                                thumbnailProvider = { lure ->
                                    val thumbnailFlow = remember(lure.lure.id) {
                                        viewModel.lureThumbnail(lure.lure.id)
                                    }

                                    val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                    ThumbnailBox(
                                        thumbnail = thumbnail,
                                        imageVector = AppIcons.Default.Lure,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            )
                        }
                        BaitSelectionField(
                            items = baitsSorted,
                            selectedItem = selectedBait,
                            onSelected = { bait -> viewModel.updateBait(bait) },
                            modifier = Modifier.fillMaxWidth(),
                            onAdd = { showAddBaitDialog = true },
                            onClear = { viewModel.clearBait() },
                            thumbnailProvider = { bait ->
                                val thumbnailFlow = remember(bait.id) {
                                    viewModel.baitThumbnail(bait.id)
                                }

                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.Worm,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        )
                        FishingMethodSelectionField(
                            items = fishingMethodsSorted,
                            selectedItem = selectedFishingMethod,
                            onSelected = { item -> viewModel.updateFishingMethod(item) },
                            modifier = Modifier.fillMaxWidth(),
                            onAdd = { showAddFishingMethodDialog = true },
                            onClear = { viewModel.clearFishingMethod() },
                            thumbnailProvider = { item ->
                                val thumbnailFlow = remember(item.id) {
                                    viewModel.fishingMethodThumbnail(item.id)
                                }

                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.FishingRod,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        )

                        // Hole Number
                        if (appSettings.fish.showHoleNumber) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StepperField(
                                    label = "Hole #",
                                    value = fish.holeNumber?.toString() ?: "0",
                                    onValueChange = { hole ->
                                        viewModel.updateHoleNumber(
                                            hole.toIntOrNull() ?: 0
                                        )
                                    },
                                    onIncrement = {
                                        viewModel.updateHoleNumber(fish.holeNumber?.plus(1) ?: 1)
                                    },
                                    onDecrement = {
                                        val current = fish.holeNumber ?: 0
                                        if (current > 1) {
                                            viewModel.updateHoleNumber(
                                                fish.holeNumber?.minus(1) ?: 1
                                            )
                                        }
                                    },
                                    buttonSize = 32.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Where was it caught
                        BodyOfWaterSelectionField(
                            items = bodiesOfWaterSorted,
                            selectedItem = selectedBodyOfWater,
                            onSelected = { bodyOfWater -> viewModel.updateBodyOfWater(bodyOfWater) },
                            onAdd = { showAddBodyOfWaterDialog = true },
                            onClear = { viewModel.clearBodyOfWater() },
                            modifier = Modifier.fillMaxWidth(),
                            thumbnailProvider = { bodyOfWater ->
                                val thumbnailFlow = remember(bodyOfWater.id) {
                                    viewModel.bodyOfWaterThumbnail(bodyOfWater.id)
                                }

                                val thumbnail by thumbnailFlow.collectAsState(initial = null)

                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.BodyOfWater,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val tripLat = trip.latitude
                            val eventLat = event.event.latitude
                            val fishLat = fish.latitude

                            // Precedence logic: Use Event if it exists, otherwise use Trip
                            val activeLat = fishLat ?: eventLat ?: tripLat

                            if (activeLat != null) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "GPS Location",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.alpha(if (fishLat == null) 0.6f else 1f )

                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            OutlinedButton(
                                enabled = hasLocationPermission,
                                onClick = {
                                    scope.launch {
                                        val location = viewModel.fetchLocation()
                                        viewModel.updateLocation(
                                            location?.latitude ?: 0.0,
                                            location?.longitude ?: 0.0
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Use Current Location")
                            }
                        }

                        PhotoPickerRow(
                            photos = photos,
                            onPhotoSelected = { uri ->
                                scope.launch {
                                    val metadata = viewModel.getPhotoMetadata(uri)
                                    val exists = photos.find { it.hashcode == metadata.hashcode }
                                    if (exists == null) {
                                        viewModel.addPhoto(
                                            FishPhoto(
                                                uri = uri.toString(),
                                                hashcode = metadata.hashcode,
                                                thumbnail = metadata.thumbnail,
                                                parentId = fish.id
                                            )
                                        )
                                    }
                                }
                            },
                            onPhotoTaken = { uri ->
                                scope.launch {
                                    val metadata = viewModel.getPhotoMetadata(uri)
                                    viewModel.addPhoto(
                                        FishPhoto(
                                            uri = uri.toString(),
                                            hashcode = metadata.hashcode,
                                            thumbnail = metadata.thumbnail,
                                            parentId = fish.id
                                        )
                                    )
                                }
                            },
                            onPhotoDeleted = { photo ->
                                viewModel.deletePhoto(photo as FishPhoto)
                            }
                        )
                    }
                }
            }

            if (showDatePicker) {
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = draftFish?.timestamp?.toUtcMidnight(),
                    selectableDates = object : SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                            val startMidnight = startTime.toUtcMidnight()
                            val endMidnight = endTime.toUtcMidnight()
                            return utcTimeMillis in startMidnight..endMidnight
                        }

                        override fun isSelectableYear(year: Int): Boolean {
                            val startYear =
                                Instant.ofEpochMilli(startTime).atZone(ZoneId.systemDefault()).year
                            val endYear = Instant.ofEpochMilli(endTime).atZone(ZoneId.systemDefault()).year
                            return year in startYear..endYear
                        }
                    }
                )

                DatePickerDialog(
                    onDismissRequest = { showDatePicker = !showDatePicker },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let {
                                val newDate = updateDate(timestamp, it)
                                viewModel.updateTimestamp(
                                    newDate,
                                    startTime,
                                    endTime,
                                    onClamped = { toStart ->
                                        if (toStart) {
                                            Toast.makeText(
                                                context,
                                                "Catch time auto-adjusted to event start time.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        else {
                                            Toast.makeText(
                                                context,
                                                "Catch time auto-adjusted to event end time.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                            showDatePicker = !showDatePicker
                        }) { Text("OK") }
                    }
                ) { DatePicker(state = datePickerState) }
            }
            if (showTimePicker) {
                val localDateTime = timestamp.toLocalDateTime()
                val timePickerState = rememberTimePickerState(
                    initialHour = localDateTime.hour,
                    initialMinute = localDateTime.minute,
                    is24Hour = false
                )

                AlertDialog(
                    onDismissRequest = { showTimePicker = !showTimePicker },
                    confirmButton = {
                        TextButton(onClick = {
                            val newTime = updateTime(timestamp, timePickerState.hour, timePickerState.minute)
                            viewModel.updateTimestamp(
                                newTime,
                                startTime,
                                endTime,
                                onClamped = { toStart ->
                                    if (toStart)
                                        Toast.makeText(
                                            context,
                                            "Catch time auto-adjusted to event start time.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    else
                                        Toast.makeText(
                                            context,
                                            "Catch time auto-adjusted to event end time.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                }
                            )
                            showTimePicker = !showTimePicker
                        }) { Text("OK") }
                    },
                    text = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TimePicker(state = timePickerState)
                        }
                    }
                )
            }
        }
    }

    // New Species Dialog
    if (showAddSpeciesDialog) {
        NewSpeciesDialog(
            maxLength = appSettings.length.maxSpeciesNameLength,
            onDismiss = {
                showAddSpeciesDialog = !showAddSpeciesDialog
            },
            onConfirm = { name ->
                viewModel.addAndSelectSpecies(Species(name = name)) {
                    showAddSpeciesDialog = !showAddSpeciesDialog
                }
            }
        )
    }

    if (showAddBaitDialog) {
        NewBaitDialog(
            onDismiss = {
                showAddBaitDialog = !showAddBaitDialog
            },
            maxLength = appSettings.length.maxBaitNameLength,
            onConfirm = { name ->
                viewModel.addAndSelectBait(Bait(name = name)) {
                    showAddBaitDialog = !showAddBaitDialog
                }
            }
        )
    }

    if (showAddBodyOfWaterDialog) {
        NewBodyOfWaterDialog(
            maxLength = appSettings.length.maxBodyOfWaterNameLength,
            onDismiss = {
                showAddBodyOfWaterDialog = !showAddBodyOfWaterDialog
            },
            onConfirm = { name ->
                viewModel.addAndSelectBodyOfWater(BodyOfWater(name = name)) {
                    showAddBodyOfWaterDialog = !showAddBodyOfWaterDialog
                }
            }
        )
    }

    if (showAddFishingMethodDialog) {
        NewFishingMethodDialog(
            onDismiss = {
                showAddFishingMethodDialog = !showAddFishingMethodDialog
            },
            maxLength = appSettings.length.maxFishingMethodNameLength,
            onConfirm = { name ->
                viewModel.addAndSelectFishingMethod(FishingMethod(name = name)) {
                    showAddFishingMethodDialog = !showAddFishingMethodDialog
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FractionalLengthField(
    label: String,
    wholeValue: String,
    fractionValue: Double,
    onLengthChanged: (whole: Int, fraction: Double) -> Unit,
    modifier: Modifier = Modifier,
    wholeWeight: Float = 0.5f
) {
    val fractions = remember {
        listOf(
            "0" to 0.0,
            "⅛" to 0.125, // Unicode for 1/8
            "¼" to 0.25,  // Unicode for 1/4
            "⅜" to 0.375, // Unicode for 3/8
            "½" to 0.5,   // Unicode for 1/2
            "⅝" to 0.625, // Unicode for 5/8
            "¾" to 0.75,  // Unicode for 3/4
            "⅞" to 0.875  // Unicode for 7/8
        )
    }

    var dropdownExpanded by remember { mutableStateOf(false) }

    // Identify current active selected fraction label match
    val currentFractionLabel = remember(fractionValue) {
        fractions.minByOrNull { abs(it.second - fractionValue) }?.first ?: "0"
    }

    val safeWholeWeight = wholeWeight.coerceIn(0.1f, 0.9f)
    val fractionWeight = 1f - safeWholeWeight

    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StepperField(
                value = wholeValue,
                onValueChange = { input ->
                    val cleanInput = input.filter { it.isDigit() }
                    val wholeInt = cleanInput.toIntOrNull() ?: 0
                    onLengthChanged(wholeInt.coerceAtLeast(0), fractionValue)
                },
                onIncrement = {
                    val wholeInt = wholeValue.toIntOrNull() ?: 0
                    onLengthChanged(wholeInt + 1, fractionValue)
                },
                onDecrement = {
                    val wholeInt = wholeValue.toIntOrNull() ?: 0
                    if (wholeInt > 0) {
                        onLengthChanged(wholeInt - 1, fractionValue)
                    }
                },
                modifier = Modifier.weight(safeWholeWeight),
                minValue = 0,
                buttonSize = 32.dp,
                labelAlignment = TextAlign.Center
            )

            // Fraction Item Selection Dropdown Trigger Box
            Box(modifier = Modifier.weight(fractionWeight)) {
                OutlinedTextField(
                    value = currentFractionLabel,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    textStyle = TextStyle(textAlign = TextAlign.Right),
                    singleLine = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Fraction",
                            modifier = Modifier
                                .size(20.dp)
                                .offset(x = (-2).dp)
                        )
                    },
                    // Wrapping the entire text area as a button click target
                    interactionSource = remember { MutableInteractionSource() }
                        .also { interactionSource ->
                            LaunchedEffect(interactionSource) {
                                interactionSource.interactions.collect { interaction ->
                                    if (interaction is PressInteraction.Release) {
                                        dropdownExpanded = true
                                    }
                                }
                            }
                        }
                )

                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier
                        .requiredWidth(64.dp)
                        .fillMaxHeight(0.4f)
                ) {
                    fractions.forEach { (label, value) ->
                        // Check if this specific item is the one currently selected
                        // We use a small delta check (0.001) to safely compare Double values
                        val isSelected = abs(value - fractionValue) < 0.001

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        // Optional: Make the text bold if it's selected
                                        fontWeight =
                                            if (isSelected) FontWeight.Bold
                                            else FontWeight.Normal
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            modifier = Modifier.background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            // Highlight the background and text color of the selected item
                            colors = MenuDefaults.itemColors(
                                textColor =
                                    if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                            ),
                            onClick = {
                                val currentWhole = wholeValue.toIntOrNull() ?: 0
                                onLengthChanged(currentWhole.coerceAtLeast(0), value)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckBoxWithText(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Surface(
        onClick = { if (enabled) onCheckedChange(!checked) },
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = if (enabled) onCheckedChange else null,
                enabled = enabled,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
        }
    }
}