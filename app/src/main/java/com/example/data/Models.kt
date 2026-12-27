package com.example.data

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.Amber400
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Mint400
import com.example.ui.theme.Sapphire400

enum class IDroidTab(@StringRes val labelRes: Int) {
    HOME(R.string.nav_home),
    CONTROL(R.string.nav_control),
    ISLAND(R.string.nav_island),
    DEVICE(R.string.nav_device),
}

enum class NetworkTransport {
    WIFI,
    CELLULAR,
    OTHER,
    OFFLINE,
}

enum class IslandAccent(val key: String, val color: Color, val labelAr: String) {
    SAPPHIRE("sapphire", Sapphire400, "ياقوتي"),
    EMERALD("emerald", Mint400, "زمردي"),
    AMBER("amber", Amber400, "عنبر"),
    INDIGO("indigo", Indigo400, "نيلي");

    companion object {
        fun fromKey(key: String?): IslandAccent = entries.firstOrNull { it.key == key } ?: SAPPHIRE
    }
}

enum class IslandEventMode(@StringRes val labelRes: Int) {
    IDLE(R.string.island_event_idle),
    CHARGING(R.string.island_event_charging),
    TIMER(R.string.island_event_timer),
    CALL(R.string.island_event_call),
    NOTICE(R.string.island_event_notice),
}

data class IslandConfig(
    val enabled: Boolean = true,
    val widthDp: Float = 132f,
    val heightDp: Float = 36f,
    val topOffsetDp: Float = 8f,
    val accent: IslandAccent = IslandAccent.SAPPHIRE,
    val presetKey: String = "infinix",
) {
    companion object {
        val INFINIX_SMART_8_PRO = IslandConfig(
            enabled = true,
            widthDp = 132f,
            heightDp = 36f,
            topOffsetDp = 8f,
            accent = IslandAccent.SAPPHIRE,
            presetKey = "infinix",
        )
        val COMPACT = IslandConfig(
            enabled = true,
            widthDp = 104f,
            heightDp = 30f,
            topOffsetDp = 6f,
            accent = IslandAccent.EMERALD,
            presetKey = "compact",
        )
        val WIDE = IslandConfig(
            enabled = true,
            widthDp = 176f,
            heightDp = 40f,
            topOffsetDp = 10f,
            accent = IslandAccent.INDIGO,
            presetKey = "wide",
        )
    }
}

data class BatteryTelemetry(
    val percent: Int = 0,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val temperatureCelsius: Float = 0f,
    val voltageMv: Int = 0,
    val isHealthGood: Boolean = true,
    val chargeSourceLabel: String = "",
)

data class StorageTelemetry(
    val totalGb: Float = 0f,
    val usedGb: Float = 0f,
    val availableGb: Float = 0f,
) {
    val usedFraction: Float
        get() = if (totalGb > 0f) (usedGb / totalGb).coerceIn(0f, 1f) else 0f
}

data class MemoryTelemetry(
    val totalGb: Float = 0f,
    val usedGb: Float = 0f,
    val availableGb: Float = 0f,
    val isLowMemory: Boolean = false,
) {
    val usedFraction: Float
        get() = if (totalGb > 0f) (usedGb / totalGb).coerceIn(0f, 1f) else 0f
}

data class DisplayTelemetry(
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val densityDpi: Int = 0,
    val refreshRateHz: Float = 60f,
    val maxSupportedHz: Float = 60f,
)

data class DeviceSnapshot(
    val manufacturer: String = "",
    val model: String = "",
    val brand: String = "",
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val hardware: String = "",
    val primaryAbi: String = "",
    val isInfinixSmart8Pro: Boolean = false,
    val battery: BatteryTelemetry = BatteryTelemetry(),
    val storage: StorageTelemetry = StorageTelemetry(),
    val memory: MemoryTelemetry = MemoryTelemetry(),
    val display: DisplayTelemetry = DisplayTelemetry(),
    val network: NetworkTransport = NetworkTransport.OFFLINE,
    val torchAvailable: Boolean = false,
    val isDefaultLauncher: Boolean = false,
)

data class IDroidUiState(
    val selectedTab: IDroidTab = IDroidTab.HOME,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val islandConfig: IslandConfig = IslandConfig.INFINIX_SMART_8_PRO,
    val islandExpanded: Boolean = false,
    val islandEventMode: IslandEventMode = IslandEventMode.IDLE,
    val device: DeviceSnapshot = DeviceSnapshot(),
    val torchEnabled: Boolean = false,
    val focusModeEnabled: Boolean = false,
    val windowBrightness: Float = 0.65f,
    val mediaVolumeFraction: Float = 0.5f,
    val mediaVolumePercent: Int = 50,
    val clockTime: String = "00:00",
    val clockDate: String = "",
    val greetingRes: Int = R.string.home_greeting_afternoon,
    val timerRunning: Boolean = false,
    val timerSeconds: Int = 0,
)
