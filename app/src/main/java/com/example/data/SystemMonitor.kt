package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import kotlin.math.roundToInt

class SystemMonitor(private val context: Context) {

    fun snapshot(): LiveSystemStatus {
        val battery = readBattery()
        val wifiConnected = readWifiConnected()
        val volume = readMediaVolume()
        val brightness = readBrightnessPercent()
        val (usedRam, totalRam) = readMemoryGb()
        val (usedStorage, totalStorage) = readStorageGb()
        val (resolution, refreshHz) = readDisplayInfo()

        val modelName = buildString {
            val m = Build.MANUFACTURER.orEmpty()
            val model = Build.MODEL.orEmpty()
            if (model.startsWith(m, ignoreCase = true)) {
                append(model)
            } else {
                append(m.replaceFirstChar { it.uppercase() })
                append(" ")
                append(model)
            }
        }.ifBlank { "Android Tablet" }

        return LiveSystemStatus(
            batteryPercent = battery.first,
            isCharging = battery.second,
            batteryTempC = battery.third,
            wifiConnected = wifiConnected,
            wifiLabel = if (wifiConnected) "Wi-Fi Connected" else "Offline",
            mediaVolumePercent = volume.first,
            maxVolume = volume.second,
            screenBrightnessPercent = brightness,
            usedRamGb = usedRam,
            totalRamGb = totalRam,
            usedStorageGb = usedStorage,
            totalStorageGb = totalStorage,
            deviceModel = modelName,
            androidVersion = Build.VERSION.RELEASE ?: "14",
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
            refreshRateHz = refreshHz,
            resolutionText = resolution,
        )
    }

    private fun readBattery(): Triple<Int, Boolean, Float> {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull() ?: return Triple(85, false, 29.0f)

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else 85

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 290)
        val tempC = (rawTemp / 10f).coerceIn(0f, 80f)
        return Triple(pct.coerceIn(0, 100), charging, tempC)
    }

    private fun readWifiConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun readMediaVolume(): Pair<Int, Int> {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return 60 to 15
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        return ((current * 100f) / max).roundToInt() to max
    }

    fun tryAdjustMediaVolume(fraction: Float): Boolean {
        return runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            true
        }.getOrDefault(false)
    }

    private fun readBrightnessPercent(): Int {
        return runCatching {
            val raw = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            ((raw / 255f) * 100f).roundToInt().coerceIn(5, 100)
        }.getOrDefault(75)
    }

    private fun readMemoryGb(): Pair<Float, Float> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return 4.0f to 8.0f
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val total = (info.totalMem / 1_073_741_824f).coerceAtLeast(1f)
        val avail = (info.availMem / 1_073_741_824f).coerceIn(0f, total)
        return (total - avail) to total
    }

    private fun readStorageGb(): Pair<Float, Float> {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = (stat.totalBytes / 1_073_741_824f).coerceAtLeast(1f)
            val free = (stat.availableBytes / 1_073_741_824f).coerceIn(0f, total)
            (total - free) to total
        }.getOrDefault(48f to 256f)
    }

    private fun readDisplayInfo(): Pair<String, Int> {
        val dm = context.getSystemService(DisplayManager::class.java)
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        val mode = display?.mode
        val resText = if (mode != null) "${mode.physicalWidth} × ${mode.physicalHeight}" else "3200 × 2136"
        val hz = (display?.refreshRate ?: 120f).roundToInt()
        return resText to hz
    }

    fun isAndroidAppInstalled(appId: DesktopAppId): Boolean {
        val pkg = appId.androidPackage ?: return false
        return runCatching {
            context.packageManager.getLaunchIntentForPackage(pkg) != null
        }.getOrDefault(false)
    }

    /**
     * Attempts to launch the native Android app associated with a Dock icon.
     * Returns true if an external Android app or system Settings panel was launched.
     */
    fun launchNativeApp(appId: DesktopAppId): Boolean {
        val pm = context.packageManager
        val pkg = appId.androidPackage
        if (pkg != null) {
            val intent = pm.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
            }
        }
        val fallback = appId.fallbackAction ?: return false
        val fallbackIntent = if (fallback.startsWith("http")) {
            Intent(Intent.ACTION_VIEW, Uri.parse(fallback))
        } else {
            Intent(fallback)
        }
        fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)
    }

    fun openAndroidSettings(action: String = Settings.ACTION_SETTINGS): Boolean {
        return runCatching {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openDefaultLauncherPicker(): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
