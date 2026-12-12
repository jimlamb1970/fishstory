package com.funjim.fishstory.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funjim.fishstory.model.*
import com.funjim.fishstory.repository.ConfigurationRepository
import com.funjim.fishstory.ui.utils.LocationProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val configRepo: ConfigurationRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {
    private val _hasLocationPermission = MutableStateFlow(locationProvider.hasLocationPermission())
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    val appSettings: StateFlow<AppSettings> = configRepo.appSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    // Call this whenever the app starts up or right after the permission dialog closes
    fun refreshPermissionStatus() {
        _hasLocationPermission.value = locationProvider.hasLocationPermission()
    }

    fun updateTheme(theme: String) {
        viewModelScope.launch {
            configRepo.updateColorTheme(theme)
        }
    }
}

class MainViewModelFactory(
    private val configRepo: ConfigurationRepository,
    private val locationProvider: LocationProvider
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(
                configRepo = configRepo,
                locationProvider = locationProvider) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}