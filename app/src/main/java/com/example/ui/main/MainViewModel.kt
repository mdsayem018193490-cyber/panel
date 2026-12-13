package com.example.ui.main

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import com.example.model.DeviceDetails
import com.example.model.PanelUiState
import com.example.state.PanelStateHolder
import com.example.util.DeviceInfoReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainDashboardState(
    val deviceDetails: DeviceDetails,
    val hasOverlayPermission: Boolean,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val panelState: StateFlow<PanelUiState> = PanelStateHolder.state

    private val _dashboardState = MutableStateFlow(
        MainDashboardState(
            deviceDetails = DeviceInfoReader.read(application),
            hasOverlayPermission = Settings.canDrawOverlays(application),
        ),
    )
    val dashboardState: StateFlow<MainDashboardState> = _dashboardState.asStateFlow()

    fun refreshStatus() {
        val context = getApplication<Application>()
        _dashboardState.update {
            it.copy(
                deviceDetails = DeviceInfoReader.read(context),
                hasOverlayPermission = Settings.canDrawOverlays(context),
            )
        }
    }
}
