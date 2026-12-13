package com.example.state

import com.example.model.CrosshairStyle
import com.example.model.GameTarget
import com.example.model.PanelTab
import com.example.model.PanelUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object PanelStateHolder {
    private val _state = MutableStateFlow(PanelUiState())
    val state: StateFlow<PanelUiState> = _state.asStateFlow()

    fun setServiceRunning(running: Boolean) {
        _state.update {
            it.copy(
                isServiceRunning = running,
                isMinimized = if (!running) false else it.isMinimized,
            )
        }
    }

    fun setMinimized(minimized: Boolean) {
        _state.update { it.copy(isMinimized = minimized) }
    }

    fun selectTab(tab: PanelTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    fun selectGame(game: GameTarget) {
        _state.update { it.copy(selectedGame = game) }
    }

    fun setFovEnabled(enabled: Boolean) {
        _state.update { it.copy(fovEnabled = enabled) }
    }

    fun setAimFov(value: Int) {
        _state.update { it.copy(aimFov = value.coerceIn(40, 320)) }
    }

    fun setFovColor(argb: Long) {
        _state.update { it.copy(fovColorArgb = argb) }
    }

    fun setFovStroke(dp: Float) {
        _state.update { it.copy(fovStrokeDp = dp.coerceIn(1f, 5f)) }
    }

    fun setCrosshairEnabled(enabled: Boolean) {
        _state.update { it.copy(crosshairEnabled = enabled) }
    }

    fun setCrosshairStyle(style: CrosshairStyle) {
        _state.update { it.copy(crosshairStyle = style) }
    }

    fun setCrosshairSize(dp: Float) {
        _state.update { it.copy(crosshairSizeDp = dp.coerceIn(12f, 64f)) }
    }

    fun setCrosshairColor(argb: Long) {
        _state.update { it.copy(crosshairColorArgb = argb) }
    }

    fun setPanelOpacity(opacity: Float) {
        _state.update { it.copy(panelOpacity = opacity.coerceIn(0.55f, 1.0f)) }
    }

    fun updateToggle(transform: (PanelUiState) -> PanelUiState) {
        _state.update(transform)
    }

    fun resetDefaults() {
        _state.update { current ->
            PanelUiState(
                isServiceRunning = current.isServiceRunning,
                isMinimized = current.isMinimized,
                activeTab = current.activeTab,
            )
        }
    }
}
