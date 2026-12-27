package com.example.system

import android.app.ActivityManager
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import com.example.data.BatteryTelemetry
import com.example.data.DeviceSnapshot
import com.example.data.DisplayTelemetry
import com.example.data.MemoryTelemetry
import com.example.data.NetworkTransport
import com.example.data.StorageTelemetry
import kotlin.math.roundToInt

class DeviceSystemManager(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val displayManager = context.getSystemService(DisplayManager::class.java)

    private val torchCameraId: String? by lazy {
        try {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            }
        } catch (_: Exception) {
            null
        }
    }

    fun readSnapshot(): DeviceSnapshot {
        val model = Build.MODEL.orEmpty()
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        val combined = "$brand $manufacturer $model".lowercase()
        val isSmart8Pro = combined.contains("infinix") &&
            (combined.contains("smart 8 pro") || combined.contains("x6525b") || combined.contains("x6525"))

        return DeviceSnapshot(
            manufacturer = manufacturer.replaceFirstChar { it.uppercase() },
            model = model,
            brand = brand.replaceFirstChar { it.uppercase() },
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            hardware = Build.HARDWARE.orEmpty().uppercase(),
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            isInfinixSmart8Pro = isSmart8Pro,
            battery = readBattery(),
            storage = readStorage(),
            memory = readMemory(),
            display = readDisplay(),
            network = readNetworkTransport(),
            torchAvailable = torchCameraId != null,
            isDefaultLauncher = isDefaultLauncher(),
        )
    }

    fun readBattery(): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val sourceLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "شاحن سريع AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "منفذ USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "شحن لاسلكي"
            else -> ""
        }
        return BatteryTelemetry(
            percent = percent,
            isCharging = isCharging,
            isFull = isFull,
            temperatureCelsius = tempTenths / 10f,
            voltageMv = voltage,
            isHealthGood = health == BatteryManager.BATTERY_HEALTH_GOOD,
            chargeSourceLabel = sourceLabel,
        )
    }

    private fun readStorage(): StorageTelemetry {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.toDouble()
            val availableBytes = stat.availableBytes.toDouble()
            val bytesPerGb = 1024.0 * 1024.0 * 1024.0
            val totalGb = (totalBytes / bytesPerGb).toFloat()
            val availGb = (availableBytes / bytesPerGb).toFloat()
            StorageTelemetry(
                totalGb = totalGb,
                usedGb = (totalGb - availGb).coerceAtLeast(0f),
                availableGb = availGb,
            )
        } catch (_: Exception) {
            StorageTelemetry()
        }
    }

    private fun readMemory(): MemoryTelemetry {
        return try {
            val info = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(info)
            val bytesPerGb = 1024.0 * 1024.0 * 1024.0
            val totalGb = (info.totalMem / bytesPerGb).toFloat()
            val availGb = (info.availMem / bytesPerGb).toFloat()
            MemoryTelemetry(
                totalGb = totalGb,
                usedGb = (totalGb - availGb).coerceAtLeast(0f),
                availableGb = availGb,
                isLowMemory = info.lowMemory,
            )
        } catch (_: Exception) {
            MemoryTelemetry()
        }
    }

    @Suppress("DEPRECATION")
    private fun readDisplay(): DisplayTelemetry {
        val defaultDisplay = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val refresh = defaultDisplay?.refreshRate ?: 60f
        val maxHz = defaultDisplay?.supportedModes?.maxOfOrNull { it.refreshRate } ?: refresh

        val metrics = DisplayMetrics()
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val (w, h) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm != null) {
            val bounds = wm.currentWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            defaultDisplay?.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
        val dpi = context.resources.displayMetrics.densityDpi

        return DisplayTelemetry(
            widthPx = w,
            heightPx = h,
            densityDpi = dpi,
            refreshRateHz = refresh,
            maxSupportedHz = maxHz,
        )
    }

    fun readNetworkTransport(): NetworkTransport {
        return try {
            val active = connectivityManager?.activeNetwork ?: return NetworkTransport.OFFLINE
            val caps = connectivityManager.getNetworkCapabilities(active) ?: return NetworkTransport.OFFLINE
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransport.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransport.CELLULAR
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> NetworkTransport.OTHER
                else -> NetworkTransport.OFFLINE
            }
        } catch (_: Exception) {
            NetworkTransport.OFFLINE
        }
    }

    fun setTorchEnabled(enabled: Boolean): Boolean {
        val id = torchCameraId ?: return false
        return try {
            cameraManager?.setTorchMode(id, enabled)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readMediaVolumeFraction(): Pair<Float, Int> {
        val am = audioManager ?: return 0.5f to 50
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        val frac = current.toFloat() / max.toFloat()
        return frac to (frac * 100f).roundToInt()
    }

    fun setMediaVolumeFraction(fraction: Float): Pair<Float, Int> {
        val clamped = fraction.coerceIn(0f, 1f)
        val am = audioManager ?: return clamped to (clamped * 100f).roundToInt()
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (clamped * max).roundToInt().coerceIn(0, max)
        try {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: Exception) {
            // Do-not-disturb restriction may prevent muting on some devices
        }
        return readMediaVolumeFraction()
    }

    fun openSettings(action: String): Boolean = safeStartActivity(Intent(action))

    fun openWifiSettings(): Boolean {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        return safeStartActivity(Intent(action)) || safeStartActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openBluetoothSettings(): Boolean = openSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openAirplaneSettings(): Boolean = openSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    fun openWirelessSettings(): Boolean = openSettings(Settings.ACTION_WIRELESS_SETTINGS)
    fun openDisplaySettings(): Boolean = openSettings(Settings.ACTION_DISPLAY_SETTINGS)
    fun openSoundSettings(): Boolean = openSettings(Settings.ACTION_SOUND_SETTINGS)
    fun openBatterySettings(): Boolean = openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS) ||
        openSettings(Settings.ACTION_SETTINGS)
    fun openSystemSettings(): Boolean = openSettings(Settings.ACTION_SETTINGS)
    fun openHomeSettings(): Boolean = openSettings(Settings.ACTION_HOME_SETTINGS) ||
        openSettings(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)

    fun isDefaultLauncher(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
            val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolveInfo?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun createHomeRoleIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return null
    }

    fun openCamera(): Boolean = safeStartActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
    fun openDialer(): Boolean = safeStartActivity(Intent(Intent.ACTION_DIAL))
    fun openMessages(): Boolean = safeStartActivity(Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_APP_MESSAGING)
    })
    fun openBrowser(): Boolean = safeStartActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
    fun openClock(): Boolean = safeStartActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS))

    private fun safeStartActivity(intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
