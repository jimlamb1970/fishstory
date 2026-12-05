package com.funjim.fishstory.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funjim.fishstory.model.*
import com.funjim.fishstory.repository.ConfigurationRepository
import com.funjim.fishstory.repository.PhotoRepository
import com.funjim.fishstory.repository.TripRepository
import com.funjim.fishstory.ui.utils.LocationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TripListViewModel(
    private val locationProvider: LocationProvider,
    private val configRepo: ConfigurationRepository,
    private val photoRepo: PhotoRepository,
    private val tripRepo: TripRepository
) : ViewModel(), LocationProvider by locationProvider {
    private val _hasLocationPermission = MutableStateFlow(locationProvider.hasLocationPermission())
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    val appSettings: StateFlow<AppSettings> = configRepo.appSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    private val _isReversed = MutableStateFlow(false)
    val isReversed = _isReversed.asStateFlow()

    private val _sortOrder = MutableStateFlow(TripSortOrder.DATE)
    val sortOrder = _sortOrder.asStateFlow()

    fun toggleReverse() { _isReversed.value = !_isReversed.value }
    fun setSortOrder(order: TripSortOrder) { _sortOrder.value = order }

    private fun applySorting(list: List<TripSummary>, order: TripSortOrder): List<TripSummary> {
        return when (order) {
            TripSortOrder.NAME -> list.sortedBy { it.trip.name }
            TripSortOrder.DATE -> list.sortedByDescending { it.trip.startDate }
            TripSortOrder.FISH_CAUGHT -> list.sortedByDescending { it.fishCaught }
        }
    }

    private val _tripFilter = MutableStateFlow(TripListFilter.COMPLETED)
    val tripFilter = _tripFilter.asStateFlow()
    fun updateTripFilter(filter: TripListFilter) { _tripFilter.value = filter }

    val uiState: StateFlow<TripListUiState> = combine(
        tripRepo.getUpcomingTripSummaries(),
        tripRepo.getActiveTripSummaries(),
        tripRepo.getPreviousTripSummaries(),
        _sortOrder,
        _isReversed
    ) { upcoming, active, previous, sortOrder, isReversed ->
        val sortedCompleted = applySorting(previous, sortOrder).let { sorted ->
            if (isReversed) sorted.reversed() else sorted
        }
        TripListUiState(
            upcomingTrips = upcoming,
            liveTrips = active,
            completedTrips = sortedCompleted,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TripListUiState(isLoading = true)
    )

    // --- Actions ---
    fun saveTrip(trip: Trip) {
        viewModelScope.launch {
            tripRepo.upsertTrip(trip)
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            tripRepo.deleteTripById(trip.id)
        }
    }

    fun addTripPhoto(tripId: String, uri: Uri) {
        viewModelScope.launch {
            photoRepo.addTripPhoto(tripId, uri) {}
                .onSuccess {  }
                .onFailure {  }
        }
    }

    fun setTripThumbnail(photo: TripPhoto) {
        viewModelScope.launch { photoRepo.setTripThumbnail(photo) }
    }

    fun deleteTripPhoto(photo: TripPhoto) {
        viewModelScope.launch { photoRepo.deleteTripPhoto(photo) }
    }

    fun tripPhotos(tripId: String): Flow<List<TripPhoto>> {
        return photoRepo.getPhotosForTrip(tripId)
            .flowOn(Dispatchers.IO)
    }

    fun tripThumbnail(tripId: String): Flow<ByteArray?> {
        return photoRepo.fetchTripThumbnail(tripId)
            .flowOn(Dispatchers.IO)
    }

    fun updateScrollbarOnLeft() {
        viewModelScope.launch {
            configRepo.updateScrollBarOnLeft(appSettings.value.display.scrollbarOnLeft.not())
        }
    }
}

data class TripListUiState(
    val upcomingTrips: List<TripSummary> = emptyList(),
    val liveTrips: List<TripSummary> = emptyList(),
    val completedTrips: List<TripSummary> = emptyList(),
    val isLoading: Boolean = false
)

class TripListViewModelFactory(
    private val locationProvider: LocationProvider,
    private val configRepo: ConfigurationRepository,
    private val photoRepo: PhotoRepository,
    private val tripRepo: TripRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TripListViewModel(
                locationProvider,
                configRepo,
                photoRepo,
                tripRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
