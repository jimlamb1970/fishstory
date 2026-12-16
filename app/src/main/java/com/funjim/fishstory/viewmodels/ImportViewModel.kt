package com.funjim.fishstory.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funjim.fishstory.model.Bait
import com.funjim.fishstory.model.BaitPhoto
import com.funjim.fishstory.model.BodyOfWater
import com.funjim.fishstory.model.BodyOfWaterPhoto
import com.funjim.fishstory.model.Event
import com.funjim.fishstory.model.EventBait
import com.funjim.fishstory.model.EventBodyOfWater
import com.funjim.fishstory.model.EventFisherman
import com.funjim.fishstory.model.EventFishingMethod
import com.funjim.fishstory.model.EventLimit
import com.funjim.fishstory.model.EventNote
import com.funjim.fishstory.model.EventPhoto
import com.funjim.fishstory.model.EventTargetSpecies
import com.funjim.fishstory.model.Fish
import com.funjim.fishstory.model.FishNote
import com.funjim.fishstory.model.FishPhoto
import com.funjim.fishstory.model.Fisherman
import com.funjim.fishstory.model.FishermanPhoto
import com.funjim.fishstory.model.FishingMethod
import com.funjim.fishstory.model.FishingMethodPhoto
import com.funjim.fishstory.model.Limit
import com.funjim.fishstory.model.LimitSpecies
import com.funjim.fishstory.model.Lure
import com.funjim.fishstory.model.LureColor
import com.funjim.fishstory.model.LureGlowColor
import com.funjim.fishstory.model.LurePhoto
import com.funjim.fishstory.model.LurePrimaryColor
import com.funjim.fishstory.model.LureSecondaryColor
import com.funjim.fishstory.model.SkyCondition
import com.funjim.fishstory.model.SkyConditionPhoto
import com.funjim.fishstory.model.Species
import com.funjim.fishstory.model.SpeciesPhoto
import com.funjim.fishstory.model.TackleBox
import com.funjim.fishstory.model.TackleBoxLure
import com.funjim.fishstory.model.Trip
import com.funjim.fishstory.model.TripBait
import com.funjim.fishstory.model.TripBodyOfWater
import com.funjim.fishstory.model.TripFisherman
import com.funjim.fishstory.model.TripFishingMethod
import com.funjim.fishstory.model.TripLimit
import com.funjim.fishstory.model.TripNote
import com.funjim.fishstory.model.TripPhoto
import com.funjim.fishstory.model.TripTargetSpecies
import com.funjim.fishstory.model.Water
import com.funjim.fishstory.model.WaterClarity
import com.funjim.fishstory.model.WaterClarityPhoto
import com.funjim.fishstory.model.Weather
import com.funjim.fishstory.repository.EnvironmentRepository
import com.funjim.fishstory.repository.FishRepository
import com.funjim.fishstory.repository.FishStoryRepository
import com.funjim.fishstory.repository.FishermanRepository
import com.funjim.fishstory.repository.LureRepository
import com.funjim.fishstory.repository.NoteRepository
import com.funjim.fishstory.repository.TripRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.max
import kotlin.math.min

enum class ImportResolution {
    SKIP,
    REPLACE,
    MERGE
}
sealed interface ImportConflict {
    data class ExistingEvent(
        val eventName: String,
        val sameTrip: Boolean = true,
        val onResolve: (resolution: ImportResolution) -> Unit
    ) : ImportConflict
    data class ExistingTrip(
        val tripName: String,
        val onResolve: (resolution: ImportResolution) -> Unit
    ) : ImportConflict
    data class RestorePhotos(
        val photoCount: Int,
        val onResolve: (includePhotos: Boolean) -> Unit
    ) : ImportConflict
}

@Serializable
data class FishStoryEventData(
    val fileType: String = "FishStoryEventData",
    val schemaVersion: Int = 1,
    val trip: Trip,
    val event: Event,
    val baits: List<Bait> = emptyList(),
    val bodiesOfWater: List<BodyOfWater> = emptyList(),
    val fishermen: List<Fisherman> = emptyList(),
    val fishingMethods: List<FishingMethod> = emptyList(),
    val limits: List<Limit> = emptyList(),
    val lures: List<Lure> = emptyList(),
    val lureColors: List<LureColor> = emptyList(),
    val eventNotes: List<EventNote> = emptyList(),
    val fishNotes: List<FishNote> = emptyList(),
    val species: List<Species> = emptyList(),
    val skyConditions: List<SkyCondition> = emptyList(),
    val tackleBoxes: List<TackleBox> = emptyList(),
    val waterClarities: List<WaterClarity> = emptyList(),
    val waterConditions: List<Water> = emptyList(),
    val weatherConditions: List<Weather> = emptyList(),
    val fish: List<Fish> = emptyList(),

    val eventBaits: List<EventBait> = emptyList(),
    val eventBodiesOfWater: List<EventBodyOfWater> = emptyList(),
    val eventFishermen: List<EventFisherman> = emptyList(),
    val eventFishingMethods: List<EventFishingMethod> = emptyList(),
    val eventLimits: List<EventLimit> = emptyList(),
    val eventTargetSpecies: List<EventTargetSpecies> = emptyList(),
    val limitSpecies: List<LimitSpecies> = emptyList(),
    val lurePrimaryColors: List<LurePrimaryColor> = emptyList(),
    val lureSecondaryColors: List<LureSecondaryColor> = emptyList(),
    val lureGlowColors: List<LureGlowColor> = emptyList(),
    val tackleBoxLures: List<TackleBoxLure> = emptyList(),
)

@Serializable
data class FishStoryTripData(
    val fileType: String = "FishStoryTripData",
    val schemaVersion: Int = 1,
    val trip: Trip,
    val events: List<Event> = emptyList(),
    val baits: List<Bait> = emptyList(),
    val bodiesOfWater: List<BodyOfWater> = emptyList(),
    val fishermen: List<Fisherman> = emptyList(),
    val fishingMethods: List<FishingMethod> = emptyList(),
    val limits: List<Limit> = emptyList(),
    val lures: List<Lure> = emptyList(),
    val lureColors: List<LureColor> = emptyList(),
    val eventNotes: List<EventNote> = emptyList(),
    val fishNotes: List<FishNote> = emptyList(),
    val tripNotes: List<TripNote> = emptyList(),
    val species: List<Species> = emptyList(),
    val skyConditions: List<SkyCondition> = emptyList(),
    val tackleBoxes: List<TackleBox> = emptyList(),
    val waterClarities: List<WaterClarity> = emptyList(),
    val waterConditions: List<Water> = emptyList(),
    val weatherConditions: List<Weather> = emptyList(),
    val fish: List<Fish> = emptyList(),

    val eventBaits: List<EventBait> = emptyList(),
    val eventBodiesOfWater: List<EventBodyOfWater> = emptyList(),
    val eventFishermen: List<EventFisherman> = emptyList(),
    val eventFishingMethods: List<EventFishingMethod> = emptyList(),
    val eventLimits: List<EventLimit> = emptyList(),
    val eventTargetSpecies: List<EventTargetSpecies> = emptyList(),

    val tripBaits: List<TripBait> = emptyList(),
    val tripBodiesOfWater: List<TripBodyOfWater> = emptyList(),
    val tripFishermen: List<TripFisherman> = emptyList(),
    val tripFishingMethods: List<TripFishingMethod> = emptyList(),
    val tripLimits: List<TripLimit> = emptyList(),
    val tripTargetSpecies: List<TripTargetSpecies> = emptyList(),

    val limitSpecies: List<LimitSpecies> = emptyList(),
    val lurePrimaryColors: List<LurePrimaryColor> = emptyList(),
    val lureSecondaryColors: List<LureSecondaryColor> = emptyList(),
    val lureGlowColors: List<LureGlowColor> = emptyList(),
    val tackleBoxLures: List<TackleBoxLure> = emptyList(),
)

@Serializable
data class FishStoryData(
    val fileType: String = "FishStoryData",
    val schemaVersion: Int = 1,
    // Main Databases
    val baits: List<Bait> = emptyList(),
    val bodiesOfWater: List<BodyOfWater> = emptyList(),
    val colors: List<LureColor> = emptyList(),
    val fishingMethods: List<FishingMethod> = emptyList(),
    val skyConditions: List<SkyCondition> = emptyList(),
    val species: List<Species> = emptyList(),
    val waterClarities: List<WaterClarity> = emptyList(),
    val fishermen: List<Fisherman> = emptyList(),
    val lures: List<Lure> = emptyList(),
    val tackleboxes: List<TackleBox> = emptyList(),
    val trips: List<Trip> = emptyList(),
    val events: List<Event> = emptyList(),
    val waterConditions: List<Water> = emptyList(),
    val weatherConditions: List<Weather> = emptyList(),
    val limits: List<Limit> = emptyList(),
    val fish: List<Fish> = emptyList(),

    val eventNotes: List<EventNote> = emptyList(),
    val fishNotes: List<FishNote> = emptyList(),
    val tripNotes: List<TripNote> = emptyList(),

    // Lure and Tackle Box Cross-References
    val lurePrimaryColors: List<LurePrimaryColor> = emptyList(),
    val lureSecondaryColors: List<LureSecondaryColor> = emptyList(),
    val lureGlowColors: List<LureGlowColor> = emptyList(),
    val tackleBoxLures: List<TackleBoxLure> = emptyList(),
    // Limit Cross-References
    val limitSpecies: List<LimitSpecies> = emptyList(),
    // Trip Cross-References
    val tripBaits: List<TripBait> = emptyList(),
    val tripBodiesOfWater: List<TripBodyOfWater> = emptyList(),
    val tripFishermen: List<TripFisherman> = emptyList(),
    val tripFishingMethods: List<TripFishingMethod> = emptyList(),
    val tripLimits: List<TripLimit> = emptyList(),
    val tripTargetSpecies: List<TripTargetSpecies> = emptyList(),
    // Event Cross-References
    val eventBaits: List<EventBait> = emptyList(),
    val eventBodiesOfWater: List<EventBodyOfWater> = emptyList(),
    val eventFishingMethods: List<EventFishingMethod> = emptyList(),
    val eventFishermen: List<EventFisherman> = emptyList(),
    val eventLimits: List<EventLimit> = emptyList(),
    val eventTargetSpecies: List<EventTargetSpecies> = emptyList(),

    val baitPhotos: List<BaitPhoto> = emptyList(),
    val bodyOfWaterPhotos: List<BodyOfWaterPhoto> = emptyList(),
    val eventPhotos: List<EventPhoto> = emptyList(),
    val fishPhotos: List<FishPhoto> = emptyList(),
    val fishermanPhotos: List<FishermanPhoto> = emptyList(),
    val fishingMethodPhotos: List<FishingMethodPhoto> = emptyList(),
    val lurePhotos: List<LurePhoto> = emptyList(),
    val skyConditionPhotos: List<SkyConditionPhoto> = emptyList(),
    val speciesPhotos: List<SpeciesPhoto> = emptyList(),
    val tripPhotos: List<TripPhoto> = emptyList(),
    val waterClarityPhotos: List<WaterClarityPhoto> = emptyList(),
)

class ImportViewModel(
    private val repository: FishStoryRepository,
    private val envRepo: EnvironmentRepository,
    private val fishermanRepo: FishermanRepository,
    private val fishRepo: FishRepository,
    private val lureRepo: LureRepository,
    private val noteRepo: NoteRepository,
    private val tripRepo: TripRepository,
) : ViewModel() {
    var isImporting by mutableStateOf(false)
        private set

    var isExporting by mutableStateOf(false)
        private set

    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val json = Json { prettyPrint = true }
    private val jsonImport = Json { ignoreUnknownKeys = true }

    var currentConflict by mutableStateOf<ImportConflict?>(value = null)
        private set

    private suspend fun processEventImportData(exportData: FishStoryEventData): Boolean {
        val baitMap = mutableMapOf<String, String>()
        val bodyOfWaterMap = mutableMapOf<String, String>()
        val fishermanMap = mutableMapOf<String, String>()
        val fishingMethodMap = mutableMapOf<String, String>()
        val limitMap = mutableMapOf<String, String>()
        val lureColorMap = mutableMapOf<String, String>()
        val lureMap = mutableMapOf<String, String>()
        val skyConditionMap = mutableMapOf<String, String>()
        val speciesMap = mutableMapOf<String, String>()
        val tackleBoxMap = mutableMapOf<String, String>()
        val waterClarityMap = mutableMapOf<String, String>()
        val waterMap = mutableMapOf<String, String>()
        val weatherMap = mutableMapOf<String, String>()

        if (exportData.event.tripId != exportData.trip.id) {
            _snackBarMessage.emit("Event not imported - conflicting trip information.")
            return false
        }

        val existingEvent = tripRepo.getEventById(exportData.event.id)
        if (existingEvent != null) {
            val resolution = suspendCancellableCoroutine { continuation ->
                currentConflict = ImportConflict.ExistingEvent(
                    eventName = exportData.event.name,
                    sameTrip = exportData.trip.id == existingEvent.tripId,
                    onResolve = { selectedResolution ->
                        currentConflict = null
                        if (continuation.isActive) {
                            continuation.resume(selectedResolution) { _, _, _ ->
                            }
                        }
                    }
                )
                continuation.invokeOnCancellation {
                    currentConflict = null
                }
            }

            when (resolution) {
                ImportResolution.SKIP -> {
                    _snackBarMessage.emit("Event not imported.")
                    return false
                }
                ImportResolution.REPLACE -> {
                    // Delete the existing event before importing
                    tripRepo.deleteEventById(exportData.event.id)
                }
                ImportResolution.MERGE -> {
                    // Just in case 'merge' is returned, don't allow it to happen
                    if (exportData.trip.id != existingEvent.tripId) {
                        _snackBarMessage.emit("Event not imported - conflicting trip information.")
                        return false
                    }
                    // Do not delete the existing event
                }
            }
        }

        val tripResult = tripRepo.findOrCreateTrip(exportData.trip)
        val startTime = min(tripResult.item.startDate, exportData.event.startTime)
        val endTime = max(tripResult.item.endDate, exportData.event.endTime)
        tripRepo.upsertTrip(tripResult.item.copy(startDate = startTime, endDate = endTime))

        // The trip id should be in the import data but just make sure it matches what was used
        // when importing the trip
        tripRepo.upsertEvent(exportData.event.copy(tripId = tripResult.item.id))

        // At this point, the trip and event will have the ids that are in the import data

        // Import and keep track of new/existing id
        // When adding bait to event, use the mapped id
        for (bait in exportData.baits) {
            val baitResult = lureRepo.findOrCreateBait(bait)
            baitMap[bait.id] = baitResult.item.id
        }
        for (eventBait in exportData.eventBaits) {
            val bait = baitMap[eventBait.baitId]
            if (bait != null) {
                lureRepo.addBaitToEvent(bait, eventBait.eventId)
            }
        }

        // Import and keep track of new/existing id
        // When adding body of water to event (and trip), use the mapped id
        for (bodyOfWater in exportData.bodiesOfWater) {
            val bodyOfWaterResult = envRepo.findOrCreateBodyOfWater(bodyOfWater)
            bodyOfWaterMap[bodyOfWater.id] = bodyOfWaterResult.item.id
        }
        for (eventBodyOfWater in exportData.eventBodiesOfWater) {
            val bodyOfWater = bodyOfWaterMap[eventBodyOfWater.bodyOfWaterId]
            if (bodyOfWater != null) {
                val newBodyOfWater = eventBodyOfWater.copy(bodyOfWaterId = bodyOfWater)
                envRepo.insertBodyOfWaterForEvent(newBodyOfWater, true)
            }
        }

        // When adding fisherman/tacklebox to event (and trip), use the mapped ids
        for (fisherman in exportData.fishermen) {
            val fishermanResult = fishermanRepo.findOrCreateFisherman(fisherman)
            fishermanMap[fisherman.id] = fishermanResult.item.id
        }
        for (tackleBox in exportData.tackleBoxes) {
            val tackleBoxResult = fishermanRepo.findOrCreateTackleBox(tackleBox)
            tackleBoxMap[tackleBox.id] = tackleBoxResult.item.id
        }
        for (eventFisherman in exportData.eventFishermen) {
            val fishermanId = fishermanMap[eventFisherman.fishermanId]
            val tackleBoxId = tackleBoxMap[eventFisherman.tackleBoxId]
            if (fishermanId != null) {
                tripRepo.addFishermanToEventAndTrip(
                    tripId = exportData.trip.id,
                    eventId = eventFisherman.eventId,
                    fishermanId = fishermanId,
                    tackleBoxId = tackleBoxId
                )
            }
        }

        // Import and keep track of new/existing id
        // When adding fishing method to event, use the mapped id
        for (fishingMethod in exportData.fishingMethods) {
            val result = lureRepo.findOrCreateFishingMethod(fishingMethod)
            fishingMethodMap[fishingMethod.id] = result.item.id
        }
        for (eventFishingMethod in exportData.eventFishingMethods) {
            val fishingMethod = fishingMethodMap[eventFishingMethod.fishingMethodId]
            if (fishingMethod != null) {
                lureRepo.addFishingMethodToEvent(fishingMethod, eventFishingMethod.eventId)
            }
        }

        // When adding target species to event (and trip), use the mapped ids
        for (species in exportData.species) {
            val speciesResult = fishRepo.findOrCreateSpecies(species)
            speciesMap[species.id] = speciesResult.item.id
        }
        for (targetSpecies in exportData.eventTargetSpecies) {
            val speciesId = speciesMap[targetSpecies.speciesId]
            if (speciesId != null) {
                tripRepo.addTargetSpeciesToEvent(
                    EventTargetSpecies(
                        eventId = targetSpecies.eventId,
                        speciesId = speciesId,
                    ),
                    cascade = true
                )
            }
        }

        // When adding limit to event, use the mapped ids
        for (limit in exportData.limits) {
            val species: List<String> = exportData.limitSpecies
                .filter { it.limitId == limit.id }
                .mapNotNull { limitSpecies ->
                    speciesMap[limitSpecies.speciesId]
                }
            val limitResult = fishRepo.findOrCreateLimit(limit, species)
            limitMap[limit.id] = limitResult.item.id
        }
        for (eventLimit in exportData.eventLimits) {
            val limitId = limitMap[eventLimit.limitId]
            if (limitId != null) {
                fishRepo.addLimitToEvent(
                    eventId = eventLimit.eventId,
                    limitId = limitId
                )
            }
        }

        // When adding colors to lures, use the mapped ids
        for (color in exportData.lureColors) {
            val colorResult = lureRepo.findOrCreateLureColor(color)
            lureColorMap[color.id] = colorResult.item.id
        }
        for (lure in exportData.lures) {
            val primaryColors: List<String> = exportData.lurePrimaryColors
                .filter { it.lureId == lure.id }
                .mapNotNull { primaryColor ->
                    lureColorMap[primaryColor.colorId]
                }
            val secondaryColors: List<String> = exportData.lureSecondaryColors
                .filter { it.lureId == lure.id }
                .mapNotNull { secondaryColor ->
                    lureColorMap[secondaryColor.colorId]
                }
            val glowColors: List<String> = exportData.lureGlowColors
                .filter { it.lureId == lure.id }
                .mapNotNull { glowColor ->
                    lureColorMap[glowColor.colorId]
                }
            val lureResult = lureRepo.findOrCreateLure(lure, primaryColors, secondaryColors, glowColors)
            lureMap[lure.id] = lureResult.item.id
        }
        // When adding lures to tackle boxes, use the mapped ids
        for (tackleBoxLure in exportData.tackleBoxLures) {
            val lureId = lureMap[tackleBoxLure.lureId]
            val tackleBoxId = tackleBoxMap[tackleBoxLure.tackleBoxId]
            if (lureId != null && tackleBoxId != null) {
                lureRepo.addLureToTackleBox(
                    tackleBoxId = tackleBoxId,
                    lureId = lureId
                )
            }
        }

        // When adding sky condition to weather, use the mapped ids
        for (condition in exportData.skyConditions) {
            val conditionResult = envRepo.findOrCreateSkyCondition(condition)
            skyConditionMap[condition.id] = conditionResult.item.id
        }
        for (weather in exportData.weatherConditions) {
            val skyCondition = skyConditionMap[weather.skyConditionId]
            val newWeather = weather.copy(skyConditionId = skyCondition)
            val weatherResult = envRepo.findOrCreateWeatherCondition(newWeather)
            weatherMap[weather.id] = weatherResult.item.id
        }

        // When adding water clarity to water, use the mapped ids
        for (clarity in exportData.waterClarities) {
            val clarityResult = envRepo.findOrCreateWaterClarity(clarity)
            waterClarityMap[clarity.id] = clarityResult.item.id
        }
        for (water in exportData.waterConditions) {
            val clarity = waterClarityMap[water.clarityId]
            val newWater = water.copy(clarityId = clarity)
            val waterResult = envRepo.findOrCreateWaterCondition(newWater)
            waterMap[water.id] = waterResult.item.id
        }

        for (fish in exportData.fish) {
            val baitId = baitMap[fish.baitId]
            val bodyOfWaterId = bodyOfWaterMap[fish.bodyOfWaterId]
            val fishermanId = fishermanMap[fish.fishermanId]
            val fishingMethodId = fishingMethodMap[fish.fishingMethodId]
            val lureId = lureMap[fish.lureId]
            val speciesId = speciesMap[fish.speciesId]
            val waterId = waterMap[fish.waterId]
            val weatherId = weatherMap[fish.weatherId]
            if ((fishermanId != null) && (speciesId != null)) {
                val newFish = fish.copy(
                    baitId = baitId,
                    bodyOfWaterId = bodyOfWaterId,
                    fishermanId = fishermanId,
                    fishingMethodId = fishingMethodId,
                    lureId = lureId,
                    speciesId = speciesId,
                    waterId = waterId,
                    weatherId = weatherId
                )
                fishRepo.upsertFish(newFish)
            }
        }

        for (note in exportData.eventNotes) {
            noteRepo.findOrCreateEventNote(note)
        }
        for (note in exportData.fishNotes) {
            noteRepo.findOrCreateFishNote(note)
        }
        return true
    }

    private suspend fun processTripImportData(exportData: FishStoryTripData): Boolean {
        val baitMap = mutableMapOf<String, String>()
        val bodyOfWaterMap = mutableMapOf<String, String>()
        val fishermanMap = mutableMapOf<String, String>()
        val fishingMethodMap = mutableMapOf<String, String>()
        val limitMap = mutableMapOf<String, String>()
        val lureColorMap = mutableMapOf<String, String>()
        val lureMap = mutableMapOf<String, String>()
        val skyConditionMap = mutableMapOf<String, String>()
        val speciesMap = mutableMapOf<String, String>()
        val tackleBoxMap = mutableMapOf<String, String>()
        val waterClarityMap = mutableMapOf<String, String>()
        val waterMap = mutableMapOf<String, String>()
        val weatherMap = mutableMapOf<String, String>()

        val existingTrip = tripRepo.getTripById(exportData.trip.id)
        if (existingTrip != null) {
            val resolution = suspendCancellableCoroutine { continuation ->
                currentConflict = ImportConflict.ExistingTrip(
                    tripName = exportData.trip.name,
                    onResolve = { selectedResolution ->
                        currentConflict = null
                        if (continuation.isActive) {
                            continuation.resume(selectedResolution) { _, _, _ ->
                            }
                        }
                    }
                )
                continuation.invokeOnCancellation {
                    currentConflict = null
                }
            }

            when (resolution) {
                ImportResolution.SKIP -> return false
                ImportResolution.REPLACE -> {
                    // Delete the existing trip before importing
                    tripRepo.deleteTripById(exportData.trip.id)
                    tripRepo.upsertTrip(exportData.trip)
                }
                ImportResolution.MERGE -> {
                    // Do not delete the existing trip
                    val startTime = min(existingTrip.startDate, exportData.trip.startDate)
                    val endTime = max(existingTrip.endDate, exportData.trip.endDate)
                    tripRepo.upsertTrip(exportData.trip.copy(startDate = startTime, endDate = endTime))
                }
            }
        } else {
            tripRepo.upsertTrip(exportData.trip)
        }

        for (event in exportData.events) {
            tripRepo.upsertEvent(event)
        }

        // Import and keep track of new/existing id
        // When adding bait to events and trip, use the mapped id
        for (bait in exportData.baits) {
            val baitResult = lureRepo.findOrCreateBait(bait)
            baitMap[bait.id] = baitResult.item.id
        }
        for (eventBait in exportData.eventBaits) {
            val bait = baitMap[eventBait.baitId]
            if (bait != null) {
                lureRepo.addBaitToEvent(bait, eventBait.eventId)
            }
        }
        for (tripBait in exportData.tripBaits) {
            val bait = baitMap[tripBait.baitId]
            if (bait != null) {
                lureRepo.addBaitToTrip(bait, tripBait.tripId)
            }
        }

        // Import and keep track of new/existing id
        // When adding body of water to events and trip, use the mapped id
        for (bodyOfWater in exportData.bodiesOfWater) {
            val bodyOfWaterResult = envRepo.findOrCreateBodyOfWater(bodyOfWater)
            bodyOfWaterMap[bodyOfWater.id] = bodyOfWaterResult.item.id
        }
        for (eventBodyOfWater in exportData.eventBodiesOfWater) {
            val bodyOfWater = bodyOfWaterMap[eventBodyOfWater.bodyOfWaterId]
            if (bodyOfWater != null) {
                val newBodyOfWater = eventBodyOfWater.copy(bodyOfWaterId = bodyOfWater)
                envRepo.insertBodyOfWaterForEvent(newBodyOfWater, false)
            }
        }
        for (tripBodyOfWater in exportData.tripBodiesOfWater) {
            val bodyOfWater = bodyOfWaterMap[tripBodyOfWater.bodyOfWaterId]
            if (bodyOfWater != null) {
                val newBodyOfWater = tripBodyOfWater.copy(bodyOfWaterId = bodyOfWater)
                envRepo.insertBodyOfWaterForTrip(newBodyOfWater, false)
            }
        }

        // When adding fisherman/tacklebox to events and trip, use the mapped ids
        for (fisherman in exportData.fishermen) {
            val fishermanResult = fishermanRepo.findOrCreateFisherman(fisherman)
            fishermanMap[fisherman.id] = fishermanResult.item.id
        }
        for (tackleBox in exportData.tackleBoxes) {
            val tackleBoxResult = fishermanRepo.findOrCreateTackleBox(tackleBox)
            tackleBoxMap[tackleBox.id] = tackleBoxResult.item.id
        }
        for (eventFisherman in exportData.eventFishermen) {
            val fishermanId = fishermanMap[eventFisherman.fishermanId]
            val tackleBoxId = tackleBoxMap[eventFisherman.tackleBoxId]
            if (fishermanId != null) {
                tripRepo.addFishermanToEvent(
                    eventId = eventFisherman.eventId,
                    fishermanId = fishermanId,
                    tackleBoxId = tackleBoxId
                )
            }
        }
        for (tripFisherman in exportData.tripFishermen) {
            val fishermanId = fishermanMap[tripFisherman.fishermanId]
            val tackleBoxId = tackleBoxMap[tripFisherman.tackleBoxId]
            if (fishermanId != null) {
                tripRepo.addFishermanToTrip(
                    tripId = tripFisherman.tripId,
                    fishermanId = fishermanId,
                    tackleBoxId = tackleBoxId
                )
            }
        }

        // Import and keep track of new/existing id
        // When adding fishing method to events and trip, use the mapped id
        for (fishingMethod in exportData.fishingMethods) {
            val result = lureRepo.findOrCreateFishingMethod(fishingMethod)
            fishingMethodMap[fishingMethod.id] = result.item.id
        }
        for (eventFishingMethod in exportData.eventFishingMethods) {
            val fishingMethod = fishingMethodMap[eventFishingMethod.fishingMethodId]
            if (fishingMethod != null) {
                lureRepo.addFishingMethodToEvent(fishingMethod, eventFishingMethod.eventId)
            }
        }
        for (tripFishingMethod in exportData.tripFishingMethods) {
            val fishingMethod = fishingMethodMap[tripFishingMethod.fishingMethodId]
            if (fishingMethod != null) {
                lureRepo.addFishingMethodToTrip(fishingMethod, tripFishingMethod.tripId)
            }
        }

        // When adding target species to events and trip, use the mapped ids
        for (species in exportData.species) {
            val speciesResult = fishRepo.findOrCreateSpecies(species)
            speciesMap[species.id] = speciesResult.item.id
        }
        for (targetSpecies in exportData.eventTargetSpecies) {
            val speciesId = speciesMap[targetSpecies.speciesId]
            if (speciesId != null) {
                tripRepo.addTargetSpeciesToEvent(
                    EventTargetSpecies(
                        eventId = targetSpecies.eventId,
                        speciesId = speciesId,
                    ),
                    cascade = false
                )
            }
        }
        for (targetSpecies in exportData.tripTargetSpecies) {
            val speciesId = speciesMap[targetSpecies.speciesId]
            if (speciesId != null) {
                tripRepo.addTargetSpeciesToTrip(
                    TripTargetSpecies(
                        tripId = targetSpecies.tripId,
                        speciesId = speciesId,
                    ),
                    cascade = false
                )
            }
        }

        // When adding limit to event, use the mapped ids
        for (limit in exportData.limits) {
            val species: List<String> = exportData.limitSpecies
                .filter { it.limitId == limit.id }
                .mapNotNull { limitSpecies ->
                    speciesMap[limitSpecies.speciesId]
                }
            val limitResult = fishRepo.findOrCreateLimit(limit, species)
            limitMap[limit.id] = limitResult.item.id
        }
        for (eventLimit in exportData.eventLimits) {
            val limitId = limitMap[eventLimit.limitId]
            if (limitId != null) {
                fishRepo.addLimitToEvent(
                    eventId = eventLimit.eventId,
                    limitId = limitId
                )
            }
        }
        for (tripLimit in exportData.tripLimits) {
            val limitId = limitMap[tripLimit.limitId]
            if (limitId != null) {
                fishRepo.addLimitToTrip(
                    tripId = tripLimit.tripId,
                    limitId = limitId
                )
            }
        }

        // When adding colors to lures, use the mapped ids
        for (color in exportData.lureColors) {
            val colorResult = lureRepo.findOrCreateLureColor(color)
            lureColorMap[color.id] = colorResult.item.id
        }
        for (lure in exportData.lures) {
            val primaryColors: List<String> = exportData.lurePrimaryColors
                .filter { it.lureId == lure.id }
                .mapNotNull { primaryColor ->
                    lureColorMap[primaryColor.colorId]
                }
            val secondaryColors: List<String> = exportData.lureSecondaryColors
                .filter { it.lureId == lure.id }
                .mapNotNull { secondaryColor ->
                    lureColorMap[secondaryColor.colorId]
                }
            val glowColors: List<String> = exportData.lureGlowColors
                .filter { it.lureId == lure.id }
                .mapNotNull { glowColor ->
                    lureColorMap[glowColor.colorId]
                }
            val lureResult = lureRepo.findOrCreateLure(lure, primaryColors, secondaryColors, glowColors)
            lureMap[lure.id] = lureResult.item.id
        }
        // When adding lures to tackle boxes, use the mapped ids
        for (tackleBoxLure in exportData.tackleBoxLures) {
            val lureId = lureMap[tackleBoxLure.lureId]
            val tackleBoxId = tackleBoxMap[tackleBoxLure.tackleBoxId]
            if (lureId != null && tackleBoxId != null) {
                lureRepo.addLureToTackleBox(
                    tackleBoxId = tackleBoxId,
                    lureId = lureId
                )
            }
        }

        // When adding sky condition to weather, use the mapped ids
        for (condition in exportData.skyConditions) {
            val conditionResult = envRepo.findOrCreateSkyCondition(condition)
            skyConditionMap[condition.id] = conditionResult.item.id
        }
        for (weather in exportData.weatherConditions) {
            val skyCondition = skyConditionMap[weather.skyConditionId]
            val newWeather = weather.copy(skyConditionId = skyCondition)
            val weatherResult = envRepo.findOrCreateWeatherCondition(newWeather)
            weatherMap[weather.id] = weatherResult.item.id
        }

        // When adding water clarity to water, use the mapped ids
        for (clarity in exportData.waterClarities) {
            val clarityResult = envRepo.findOrCreateWaterClarity(clarity)
            waterClarityMap[clarity.id] = clarityResult.item.id
        }
        for (water in exportData.waterConditions) {
            val clarity = waterClarityMap[water.clarityId]
            val newWater = water.copy(clarityId = clarity)
            val waterResult = envRepo.findOrCreateWaterCondition(newWater)
            waterMap[water.id] = waterResult.item.id
        }

        for (fish in exportData.fish) {
            val baitId = baitMap[fish.baitId]
            val bodyOfWaterId = bodyOfWaterMap[fish.bodyOfWaterId]
            val fishermanId = fishermanMap[fish.fishermanId]
            val fishingMethodId = fishingMethodMap[fish.fishingMethodId]
            val lureId = lureMap[fish.lureId]
            val speciesId = speciesMap[fish.speciesId]
            val waterId = waterMap[fish.waterId]
            val weatherId = weatherMap[fish.weatherId]
            if ((fishermanId != null) && (speciesId != null)) {
                val newFish = fish.copy(
                    baitId = baitId,
                    bodyOfWaterId = bodyOfWaterId,
                    fishermanId = fishermanId,
                    fishingMethodId = fishingMethodId,
                    lureId = lureId,
                    speciesId = speciesId,
                    waterId = waterId,
                    weatherId = weatherId
                )
                fishRepo.upsertFish(newFish)
            }
        }

        for (note in exportData.eventNotes) {
            noteRepo.findOrCreateEventNote(note)
        }
        for (note in exportData.fishNotes) {
            noteRepo.findOrCreateFishNote(note)
        }
        for (note in exportData.tripNotes) {
            noteRepo.findOrCreateTripNote(note)
        }
        return true
    }

    fun importEvent(
        context: Context,
        uri: Uri
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            isImporting = true
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use {
                    it.bufferedReader().readText()
                } ?: throw IllegalStateException("Could not read file from URI")

                val exportData = jsonImport.decodeFromString<FishStoryEventData>(jsonString)

                if (exportData.fileType == "FishStoryEventData") {
                    if (processEventImportData(exportData)) {
                        _snackBarMessage.emit("Event imported successfully!")
                    }
                } else {
                    _snackBarMessage.emit("Event not imported - invalid import data.")
                }
            } catch (e: Exception) {
                Log.e("ImportViewModel", "Event import failed", e)
                _snackBarMessage.emit("Event not imported - invalid import data.")
            } finally {
                isImporting = false
            }
        }
    }

    fun importTrip(
        context: Context,
        uri: Uri
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            isImporting = true
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use {
                    it.bufferedReader().readText()
                } ?: throw IllegalStateException("Could not read file from URI")

                val exportData = jsonImport.decodeFromString<FishStoryTripData>(jsonString)

                if (exportData.fileType == "FishStoryTripData") {
                    if (processTripImportData(exportData)) {
                        _snackBarMessage.emit("Trip successfully imported!")
                    } else {
                        _snackBarMessage.emit("Unable to import trip.")
                    }
                } else {
                    _snackBarMessage.emit("Invalid trip import data.")
                }
            } catch (e: Exception) {
                Log.e("ImportViewModel", "Failed to import trip", e)
                _snackBarMessage.emit("An error occurred importing trip.")
            } finally {
                isImporting = false
            }
        }
    }

    fun exportFullDatabase(
        context: Context,
        uri: Uri,
        includeMedia: Boolean = true
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            isExporting = true
            try {
                val allData = repository.exportAllData(includeMedia)
                val jsonString = json.encodeToString(allData)

                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(jsonString.toByteArray())
                }

                _snackBarMessage.emit("Database backed up successfully!")
            } catch (e: Exception) {
                Log.e("ImportViewModel", "Failed to backup database", e)
                _snackBarMessage.emit("An error occurred during export.")
            } finally {
                isExporting = false
            }
        }
    }

    fun importFullDatabase(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            isImporting = true
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use {
                    it.bufferedReader().readText()
                } ?: throw IllegalStateException("Could not read file from URI")

                val exportData = jsonImport.decodeFromString<FishStoryData>(jsonString)

                if (exportData.fileType == "FishStoryData") {
                    val totalPhotos = exportData.baitPhotos.size +
                            exportData.bodyOfWaterPhotos.size +
                            exportData.eventPhotos.size +
                            exportData.fishPhotos.size +
                            exportData.fishermanPhotos.size +
                            exportData.fishingMethodPhotos.size +
                            exportData.lurePhotos.size +
                            exportData.skyConditionPhotos.size +
                            exportData.speciesPhotos.size +
                            exportData.tripPhotos.size +
                            exportData.waterClarityPhotos.size

                    val finalData = if (totalPhotos > 0) {
                        val includePhotos = suspendCancellableCoroutine { continuation ->
                            currentConflict = ImportConflict.RestorePhotos(
                                photoCount = totalPhotos,
                                onResolve = { include ->
                                    currentConflict = null
                                    if (continuation.isActive) {
                                        continuation.resume(include) { _, _, _ -> }
                                    }
                                }
                            )
                            continuation.invokeOnCancellation {
                                currentConflict = null
                            }
                        }

                        if (includePhotos) {
                            exportData
                        } else {
                            exportData.copy(
                                baitPhotos = emptyList(),
                                bodyOfWaterPhotos = emptyList(),
                                eventPhotos = emptyList(),
                                fishPhotos = emptyList(),
                                fishermanPhotos = emptyList(),
                                fishingMethodPhotos = emptyList(),
                                lurePhotos = emptyList(),
                                skyConditionPhotos = emptyList(),
                                speciesPhotos = emptyList(),
                                tripPhotos = emptyList(),
                                waterClarityPhotos = emptyList()
                            )
                        }
                    } else {
                        exportData
                    }

                    repository.importAllData(finalData)
                    _snackBarMessage.emit("Database restored successfully!")
                } else {
                    _snackBarMessage.emit("Invalid backup file type.")
                }
            } catch (e: Exception) {
                Log.e("ImportViewModel", "Failed to restore database", e)
                _snackBarMessage.emit("An error occurred during import.")
            } finally {
                isImporting = false
            }
        }
    }
}

class ImportViewModelFactory(
    private val repository: FishStoryRepository,
    private val environmentRepository: EnvironmentRepository,
    private val fishermanRepository: FishermanRepository,
    private val fishRepository: FishRepository,
    private val lureRepository: LureRepository,
    private val noteRepository: NoteRepository,
    private val tripRepository: TripRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ImportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ImportViewModel(
                repository,
                environmentRepository,
                fishermanRepository,
                fishRepository,
                lureRepository,
                noteRepository,
                tripRepository,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
