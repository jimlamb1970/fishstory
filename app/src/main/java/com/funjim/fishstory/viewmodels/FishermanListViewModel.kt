package com.funjim.fishstory.viewmodels

import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funjim.fishstory.model.AppSettings
import com.funjim.fishstory.model.Fisherman
import com.funjim.fishstory.model.FishermanPhoto
import com.funjim.fishstory.model.FishermanSummary
import com.funjim.fishstory.repository.ConfigurationRepository
import com.funjim.fishstory.repository.FishermanRepository
import com.funjim.fishstory.repository.PhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FishermanListViewModel(
    private val configRepo: ConfigurationRepository,
    private val fishermanRepo: FishermanRepository,
    private val photoRepo: PhotoRepository
) : ViewModel() {
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    val appSettings: StateFlow<AppSettings> = configRepo.appSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    private val _sortOrder = MutableStateFlow(FishermanSortOrder.NAME_AZ)
    val sortOrder = _sortOrder.asStateFlow()

    private val _isReversed = MutableStateFlow(false)
    val isReversed = _isReversed.asStateFlow()

    // We use flatMapLatest so that whenever sortOrder or isReversed changes,
    // the repository fetches a new sorted flow.
    @OptIn(ExperimentalCoroutinesApi::class)
    val fishermanSummaries: StateFlow<List<FishermanSummary>> =
        combine(_sortOrder, _isReversed) { order, reversed ->
            order to reversed
        }.flatMapLatest { (order, reversed) ->
            fishermanRepo.getSortedFishermanSummaries(order, reversed)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleReverse() {
        _isReversed.value = !_isReversed.value
    }

    fun updateSortOrder(newOrder: FishermanSortOrder) {
        _sortOrder.value = newOrder
    }

    fun addFisherman(
        fisherman: Fisherman,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                fishermanRepo.addFisherman(fisherman)
                onSuccess() // ONLY runs if addFisherman completes without throwing
            } catch (_: SQLiteConstraintException) {
                _toastMessage.emit("Fisherman '${fisherman.fullName}' already exists.")
            } catch (_: Exception) {
                _toastMessage.emit("An error occurred while adding fisherman.")
            }
        }
    }

    fun deleteFisherman(fisherman: Fisherman) {
        viewModelScope.launch {
            fishermanRepo.deleteFisherman(fisherman)
        }
    }

    fun updateFisherman(
        fisherman: Fisherman,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                fishermanRepo.updateFisherman(fisherman)
                onSuccess()
            } catch (_: SQLiteConstraintException) {
                _toastMessage.emit("Fisherman '${fisherman.fullName}' already exists.")
            } catch (_: Exception) {
                _toastMessage.emit("An error occurred while updating fisherman.")
            }
        }
    }

    fun fishermanPhotos(fishermanId: String): Flow<List<FishermanPhoto>> {
        return photoRepo.getPhotosForFisherman(fishermanId)
            .flowOn(Dispatchers.IO) // Ensures DB work stays off main thread
    }
    fun fishermanThumbnail(fishermanId: String): Flow<ByteArray?> {
        return photoRepo.fetchFishermanThumbnail(fishermanId)
            .flowOn(Dispatchers.IO) // Ensures DB work stays off main thread
    }
    fun addFishermanPhoto(fishermanId: String, uri: Uri) {
        viewModelScope.launch {
            photoRepo.addFishermanPhoto(fishermanId, uri) {}
                .onSuccess {  }
                .onFailure {  }
        }
    }
    fun deleteFishermanPhoto(photo: FishermanPhoto) {
        viewModelScope.launch { photoRepo.deleteFishermanPhoto(photo) }
    }
    fun setFishermanThumbnail(photo: FishermanPhoto) {
        viewModelScope.launch { photoRepo.setFishermanThumbnail(photo) }
    }

    fun updateScrollbarOnLeft() {
        viewModelScope.launch {
            configRepo.updateScrollBarOnLeft(appSettings.value.display.scrollbarOnLeft.not())
        }
    }
}

class FishermanListViewModelFactory(
    private val configRepo: ConfigurationRepository,
    private val fishermanRepo: FishermanRepository,
    private val photoRepo: PhotoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FishermanListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FishermanListViewModel(
                configRepo = configRepo,
                fishermanRepo = fishermanRepo,
                photoRepo = photoRepo
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}