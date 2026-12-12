package com.funjim.fishstory.viewmodels

import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funjim.fishstory.model.*
import com.funjim.fishstory.repository.ConfigurationRepository
import com.funjim.fishstory.repository.FishRepository
import com.funjim.fishstory.repository.LureRepository
import com.funjim.fishstory.repository.PhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FishingMethodViewModel(
    configRepo: ConfigurationRepository,
    fishRepo: FishRepository,
    private val lureRepo: LureRepository,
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

    val allFishingMethods: StateFlow<List<FishingMethod>> = lureRepo.allFishingMethods
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val fishingMethodSummaries: StateFlow<List<FishingMethodSummary>> = fishRepo.fishingMethodSummaries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addFishingMethod(
        item: FishingMethod,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                lureRepo.addFishingMethod(item)
                onSuccess()
            } catch (_: SQLiteConstraintException) {
                _toastMessage.emit("Fishing Method '${item.name}' already exists.")
            } catch (_: Exception) {
                _toastMessage.emit("An error occurred while adding fishing method.")
            }
        }
    }

    fun updateFishingMethod(
        item: FishingMethod,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                lureRepo.updateFishingMethod(item)
                onSuccess()
            } catch (_: SQLiteConstraintException) {
                _toastMessage.emit("Fishing Method '${item.name}' already exists.")
            } catch (_: Exception) {
                _toastMessage.emit("An error occurred while updating fishing method.")
            }
        }
    }

    fun deleteFishingMethod(fishingMethod: FishingMethod) {
        viewModelScope.launch {
            lureRepo.deleteFishingMethod(fishingMethod)
        }
    }

    fun fishingMethodThumbnail(id: String): Flow<ByteArray?> {
        return photoRepo.fetchFishingMethodThumbnail(id).flowOn(Dispatchers.IO)
    }

    fun deleteFishingMethodThumbnail(id: String) {
        viewModelScope.launch {
            photoRepo.deleteFishingMethodThumbnail(id)
        }
    }

    fun updateFishingMethodThumbnail(id: String, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            photoRepo.updateFishingMethodThumbnail(id, uri)
        }
    }
}

class FishingMethodViewModelFactory(
    private val configRepo: ConfigurationRepository,
    private val fishRepo: FishRepository,
    private val lureRepo: LureRepository,
    private val photoRepo: PhotoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FishingMethodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FishingMethodViewModel(
                configRepo = configRepo,
                fishRepo = fishRepo,
                lureRepo = lureRepo,
                photoRepo = photoRepo
                ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
