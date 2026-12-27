package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.IDroidTab
import com.example.data.IDroidUiState
import com.example.data.IslandAccent
import com.example.data.IslandConfig
import com.example.data.IslandEventMode
import com.example.data.PreferencesRepository
import com.example.system.DeviceSystemManager
import com.example.ui.theme.AppThemeMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class IDroidViewModel(application: Application) : AndroidViewModel(application) {

    val systemManager = DeviceSystemManager(application)
    private val preferences = PreferencesRepository(application)

    private val _uiState = MutableStateFlow(IDroidUiState())
    val uiState: StateFlow<IDroidUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val dateFormat = SimpleDateFormat("EEEE، d MMMM", Locale.forLanguageTag("ar"))

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val battery = systemManager.readBattery()
            _uiState.update { state ->
                val updatedMode = if (battery.isCharging && state.islandEventMode == IslandEventMode.IDLE) {
                    IslandEventMode.CHARGING
                } else {
                    state.islandEventMode
                }
                state.copy(
                    device = state.device.copy(battery = battery),
                    islandEventMode = updatedMode,
                )
            }
        }
    }

    init {
        refreshDeviceSnapshot()
        updateClock()

        try {
            application.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            // Safe guard if receiver registration fails in restricted test contexts
        }

        viewModelScope.launch {
            preferences.settingsFlow.collect { saved ->
                _uiState.update {
                    it.copy(
                        themeMode = saved.themeMode,
                        islandConfig = saved.islandConfig,
                        focusModeEnabled = saved.focusModeEnabled,
                    )
                }
            }
        }

        // Live clock ticker
        viewModelScope.launch {
            while (isActive) {
                updateClock()
                delay(15_000L)
            }
        }

        // Interactive stopwatch ticker when running
        viewModelScope.launch {
            while (isActive) {
                if (_uiState.value.timerRunning) {
                    delay(1_000L)
                    if (_uiState.value.timerRunning) {
                        _uiState.update { it.copy(timerSeconds = it.timerSeconds + 1) }
                    }
                } else {
                    delay(200L)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {
            // Ignore if already unregistered
        }
        if (_uiState.value.torchEnabled) {
            systemManager.setTorchEnabled(false)
        }
    }

    fun selectTab(tab: IDroidTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        if (tab == IDroidTab.DEVICE || tab == IDroidTab.HOME || tab == IDroidTab.CONTROL) {
            refreshDeviceSnapshot()
        }
    }

    fun refreshDeviceSnapshot() {
        val snapshot = systemManager.readSnapshot()
        val (volFrac, volPct) = systemManager.readMediaVolumeFraction()
        _uiState.update {
            it.copy(
                device = snapshot,
                mediaVolumeFraction = volFrac,
                mediaVolumePercent = volPct,
            )
        }
    }

    fun toggleIslandExpanded() {
        _uiState.update { it.copy(islandExpanded = !it.islandExpanded) }
    }

    fun collapseIsland() {
        _uiState.update { it.copy(islandExpanded = false) }
    }

    fun setIslandEventMode(mode: IslandEventMode) {
        _uiState.update {
            it.copy(
                islandEventMode = mode,
                islandExpanded = mode != IslandEventMode.IDLE,
            )
        }
    }

    fun setIslandEnabled(enabled: Boolean) {
        val updated = _uiState.value.islandConfig.copy(enabled = enabled)
        _uiState.update { it.copy(islandConfig = updated) }
        viewModelScope.launch { preferences.saveIslandConfig(updated) }
    }

    fun applyIslandPreset(preset: IslandConfig, label: String) {
        val updated = preset.copy(enabled = _uiState.value.islandConfig.enabled)
        _uiState.update { it.copy(islandConfig = updated) }
        viewModelScope.launch {
            preferences.saveIslandConfig(updated)
            _messages.emit(getApplication<Application>().getString(R.string.msg_preset_applied, label))
        }
    }

    fun updateIslandDimensions(
        widthDp: Float = _uiState.value.islandConfig.widthDp,
        heightDp: Float = _uiState.value.islandConfig.heightDp,
        topOffsetDp: Float = _uiState.value.islandConfig.topOffsetDp,
        accent: IslandAccent = _uiState.value.islandConfig.accent,
    ) {
        val updated = _uiState.value.islandConfig.copy(
            widthDp = widthDp.coerceIn(88f, 210f),
            heightDp = heightDp.coerceIn(26f, 48f),
            topOffsetDp = topOffsetDp.coerceIn(0f, 32f),
            accent = accent,
            presetKey = "custom",
        )
        _uiState.update { it.copy(islandConfig = updated) }
        viewModelScope.launch { preferences.saveIslandConfig(updated) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch { preferences.saveThemeMode(mode) }
    }

    fun toggleFocusMode() {
        val next = !_uiState.value.focusModeEnabled
        _uiState.update {
            it.copy(
                focusModeEnabled = next,
                islandEventMode = if (next) IslandEventMode.NOTICE else IslandEventMode.IDLE,
            )
        }
        viewModelScope.launch { preferences.saveFocusMode(next) }
    }

    fun toggleTorch() {
        val target = !_uiState.value.torchEnabled
        val ok = systemManager.setTorchEnabled(target)
        val app = getApplication<Application>()
        if (ok) {
            _uiState.update { it.copy(torchEnabled = target) }
            _messages.tryEmit(app.getString(if (target) R.string.msg_torch_on else R.string.msg_torch_off))
        } else {
            _messages.tryEmit(app.getString(R.string.msg_torch_unavailable))
        }
    }

    fun updateWindowBrightness(value: Float) {
        _uiState.update { it.copy(windowBrightness = value.coerceIn(0.08f, 1f)) }
    }

    fun updateMediaVolume(fraction: Float) {
        val (actualFrac, actualPct) = systemManager.setMediaVolumeFraction(fraction)
        _uiState.update {
            it.copy(
                mediaVolumeFraction = actualFrac,
                mediaVolumePercent = actualPct,
            )
        }
    }

    fun toggleTimer() {
        val next = !_uiState.value.timerRunning
        _uiState.update {
            it.copy(
                timerRunning = next,
                islandEventMode = if (next) IslandEventMode.TIMER else IslandEventMode.IDLE,
            )
        }
    }

    fun resetTimer() {
        _uiState.update {
            it.copy(
                timerRunning = false,
                timerSeconds = 0,
                islandEventMode = if (it.islandEventMode == IslandEventMode.TIMER) {
                    IslandEventMode.IDLE
                } else {
                    it.islandEventMode
                },
            )
        }
    }

    fun runSystemAction(action: () -> Boolean) {
        val ok = action()
        if (!ok) {
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_action_unavailable))
        }
    }

    private fun updateClock() {
        val now = Date()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 5..11 -> R.string.home_greeting_morning
            in 12..17 -> R.string.home_greeting_afternoon
            else -> R.string.home_greeting_evening
        }
        _uiState.update {
            it.copy(
                clockTime = timeFormat.format(now),
                clockDate = dateFormat.format(now),
                greetingRes = greeting,
            )
        }
    }
}
