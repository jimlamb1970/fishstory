package com.funjim.fishstory

import android.app.Application
import com.funjim.fishstory.database.FishstoryDatabase
import com.funjim.fishstory.repository.ConfigurationRepository
import com.funjim.fishstory.repository.ConfigurationRepositoryImpl
import com.funjim.fishstory.repository.EnvironmentRepository
import com.funjim.fishstory.repository.FishRepository
import com.funjim.fishstory.repository.FishStoryRepository
import com.funjim.fishstory.repository.FishermanRepository
import com.funjim.fishstory.repository.LocationRepository
import com.funjim.fishstory.repository.LureRepository
import com.funjim.fishstory.repository.NoteRepository
import com.funjim.fishstory.repository.PhotoRepository
import com.funjim.fishstory.repository.TackleBoxRepository
import com.funjim.fishstory.repository.TripRepository
import com.funjim.fishstory.ui.utils.LocationProviderImpl
import com.funjim.fishstory.viewmodels.AddEventViewModelFactory
import com.funjim.fishstory.viewmodels.AddFishViewModelFactory
import com.funjim.fishstory.viewmodels.AddTripViewModelFactory
import com.funjim.fishstory.viewmodels.BaitViewModelFactory
import com.funjim.fishstory.viewmodels.BodyOfWaterViewModelFactory
import com.funjim.fishstory.viewmodels.DashboardViewModelFactory
import com.funjim.fishstory.viewmodels.EventDetailsViewModelFactory
import com.funjim.fishstory.viewmodels.FishDetailsViewModelFactory
import com.funjim.fishstory.viewmodels.FishViewModelFactory
import com.funjim.fishstory.viewmodels.ImportViewModelFactory
import com.funjim.fishstory.viewmodels.LimitViewModelFactory
import com.funjim.fishstory.viewmodels.LureViewModelFactory
import com.funjim.fishstory.viewmodels.MainViewModelFactory
import com.funjim.fishstory.viewmodels.SkyConditionViewModelFactory
import com.funjim.fishstory.viewmodels.TripDetailsViewModelFactory
import com.funjim.fishstory.viewmodels.TripListViewModelFactory
import com.funjim.fishstory.viewmodels.WaterClarityViewModelFactory
import kotlin.getValue

class FishstoryApplication : Application() {
    val database: FishstoryDatabase by lazy { FishstoryDatabase.getDatabase(this) }

    val configurationRepository: ConfigurationRepository by lazy {
        ConfigurationRepositoryImpl(applicationContext)
    }

    val locationRepository by lazy {
        LocationRepository(context = applicationContext)
    }
    val locationProvider by lazy {
        LocationProviderImpl(locationRepository)
    }

    val environmentRepository by lazy {
        EnvironmentRepository(
            database = database,
            bodyOfWaterDao = database.bodyOfWaterDao(),
            eventDao = database.eventDao(),
            waterDao = database.waterDao(),
            weatherDao = database.weatherDao()
        )
    }

     val fishermanRepository by lazy {
        FishermanRepository(
            fishermanDao = database.fishermanDao(),
            tackleBoxDao = database.tackleBoxDao()
        )
    }

    val fishRepository by lazy {
        FishRepository(
            database = database,
            bodyOfWaterDao = database.bodyOfWaterDao(),
            eventDao = database.eventDao(),
            fishDao = database.fishDao(),
            fishermanDao = database.fishermanDao(),
            limitDao = database.limitDao(),
            lureDao = database.lureDao(),
            speciesDao = database.speciesDao(),
            tripDao = database.tripDao()
        )
    }

    val fishStoryRepository by lazy {
        FishStoryRepository(
            db = database,
            baitDao = database.baitDao(),
            bodyOfWaterDao = database.bodyOfWaterDao(),
            eventDao = database.eventDao(),
            fishDao = database.fishDao(),
            fishermanDao = database.fishermanDao(),
            limitDao = database.limitDao(),
            lureDao = database.lureDao(),
            noteDao = database.noteDao(),
            photoDao = database.photoDao(),
            speciesDao = database.speciesDao(),
            tackleBoxDao = database.tackleBoxDao(),
            tripDao = database.tripDao(),
            waterDao = database.waterDao(),
            weatherDao = database.weatherDao()
        )
    }

    val lureRepository by lazy {
        LureRepository(
            baitDao = database.baitDao(),
            fishermanDao = database.fishermanDao(),
            lureDao = database.lureDao(),
            tackleBoxDao = database.tackleBoxDao()
        )
    }

    val noteRepository by lazy {
        NoteRepository(
            noteDao = database.noteDao()
        )
    }

    val photoRepository by lazy {
        PhotoRepository(
            database = database,
            context = applicationContext,
            photoDao = database.photoDao()
        )
    }

    val tackleBoxRepository by lazy {
        TackleBoxRepository(
            lureDao = database.lureDao(),
            tackleBoxDao = database.tackleBoxDao()
        )
    }

    val tripRepository by lazy {
        TripRepository(
            database = database,
            eventDao = database.eventDao(),
            fishermanDao = database.fishermanDao(),
            speciesDao = database.speciesDao(),
            tripDao = database.tripDao()
        )
    }

    fun getAddEventViewModelFactory() = AddEventViewModelFactory(
        locationProvider = locationProvider,
        configRepository = configurationRepository,
        environmentRepository = environmentRepository,
        fishermanRepository = fishermanRepository,
        fishRepository = fishRepository,
        photoRepository = photoRepository,
        tackleBoxRepository = tackleBoxRepository,
        tripRepository = tripRepository
    )

    fun getAddFishViewModelFactory() = AddFishViewModelFactory(
        locationProvider = locationProvider,
        configRepo = configurationRepository,
        envRepo = environmentRepository,
        fishRepo = fishRepository,
        fishermanRepo = fishermanRepository,
        lureRepo = lureRepository,
        photoRepo = photoRepository,
        tripRepo = tripRepository
    )

    fun getAddTripViewModelFactory() = AddTripViewModelFactory(
        locationProvider = locationProvider,
        configRepository = configurationRepository,
        environmentRepository = environmentRepository,
        fishermanRepository = fishermanRepository,
        fishRepository = fishRepository,
        photoRepository = photoRepository,
        tackleBoxRepository = tackleBoxRepository,
        tripRepository = tripRepository
    )

    fun getBaitViewModelFactory() = BaitViewModelFactory(
        configurationRepository,
        fishRepository,
        lureRepository,
        photoRepository
    )

    fun getBodyOfWaterViewModelFactory() = BodyOfWaterViewModelFactory(
        configurationRepository,
        environmentRepository,
        fishRepository,
        photoRepository
    )

    fun getDashboardViewModelFactory() = DashboardViewModelFactory(
        locationProvider = locationProvider,
        configRepo = configurationRepository,
        envRepo = environmentRepository,
        fishRepo = fishRepository,
        photoRepo = photoRepository,
        tripRepo = tripRepository
    )

    fun getEventViewModelFactory(
        tripId: String,
        eventId: String
    ) = EventDetailsViewModelFactory(
            tripId = tripId,
            eventId = eventId,
            locationProvider = locationProvider,
            configurationRepository,
            environmentRepository,
            fishermanRepository,
            fishRepository,
            lureRepository,
            noteRepository,
            photoRepository,
            tackleBoxRepository,
            tripRepository)

    fun getFishDetailsViewModelFactory() = FishDetailsViewModelFactory(
        locationProvider = locationProvider,
        configRepo = configurationRepository,
        envRepo = environmentRepository,
        fishRepo = fishRepository,
        lureRepo = lureRepository,
        noteRepo = noteRepository,
        photoRepo = photoRepository,
        tripRepo = tripRepository
    )

    fun getFishViewModelFactory() = FishViewModelFactory(
        locationProvider = locationProvider,
        configRepo = configurationRepository,
        envRepo = environmentRepository,
        fishRepo = fishRepository,
        lureRepo = lureRepository,
        photoRepo = photoRepository,
        tripRepo = tripRepository
    )

    fun getImportViewModelFactory() = ImportViewModelFactory(
        fishStoryRepository,
        environmentRepository,
        fishermanRepository,
        fishRepository,
        lureRepository,
        noteRepository,
        photoRepository,
        tripRepository
    )

    fun getLimitViewModelFactory() = LimitViewModelFactory(
        configurationRepository,
        fishRepository,
        photoRepository
    )

    fun getLureViewModelFactory() = LureViewModelFactory(
        configRepo = configurationRepository,
        fishermanRepo = fishermanRepository,
        lureRepo = lureRepository,
        photoRepo = photoRepository
    )

    fun getMainViewModelFactory() = MainViewModelFactory(
        configRepo = configurationRepository,
        locationProvider = locationProvider,
        bodyOfWaterDao = database.bodyOfWaterDao(),
        baitDao = database.baitDao(),
        eventDao = database.eventDao(),
        fishDao = database.fishDao(),
        fishermanDao = database.fishermanDao(),
        lureDao = database.lureDao(),
        photoDao = database.photoDao(),
        speciesDao = database.speciesDao(),
        tackleBoxDao = database.tackleBoxDao(),
        tripDao = database.tripDao()
    )

    fun getSkyConditionViewModelFactory() = SkyConditionViewModelFactory(
        configurationRepository,
        environmentRepository,
        photoRepository
    )

    fun getTripDetailsViewModelFactory(tripId: String) =
        TripDetailsViewModelFactory(
            tripId = tripId,
            locationProvider = locationProvider,
            configurationRepository,
            environmentRepository,
            fishermanRepository,
            fishRepository,
            lureRepository,
            noteRepository,
            photoRepository,
            tackleBoxRepository,
            tripRepository
        )

    fun getTripListViewModelFactory() = TripListViewModelFactory(
        locationProvider = locationProvider,
        configRepo = configurationRepository,
        photoRepo = photoRepository,
        tripRepo = tripRepository
    )

    fun getWaterClarityViewModelFactory() = WaterClarityViewModelFactory(
        configurationRepository,
        environmentRepository,
        photoRepository
    )
}
