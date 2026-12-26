package com.flowos17.launcher.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.provider.Settings

data class SystemSnapshot(
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val wifiConnected: Boolean = true,
    val mobileConnected: Boolean = true,
    val bluetoothOn: Boolean = false,
    val torchOn: Boolean = false,
    val brightness: Float = 0.72f,
    val volume: Float = 0.58f
)

class SystemStatusRepository(private val context: Context) {

    private var cameraIdWithFlash: String? = null
    private var torchEnabled = false

    init {
        try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            cameraIdWithFlash = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Throwable) {
            cameraIdWithFlash = null
        }
    }

    fun readSnapshot(): SystemSnapshot {
        val (batteryPercent, isCharging) = try {
            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 86) ?: 86
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            ((level * 100) / scale).coerceIn(0, 100) to charging
        } catch (_: Throwable) {
            86 to false
        }

        val (wifi, mobile) = try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNet = cm?.activeNetwork
            val caps = if (activeNet != null) cm.getNetworkCapabilities(activeNet) else null
            val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val hasMobile = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            hasWifi to hasMobile
        } catch (_: Throwable) {
            true to true
        }

        val volume = try {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val curVol = audio?.getStreamVolume(AudioManager.STREAM_MUSIC)?.toFloat() ?: 5f
            val maxVol = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1)?.toFloat() ?: 10f
            (curVol / maxVol).coerceIn(0f, 1f)
        } catch (_: Throwable) {
            0.58f
        }

        val bright = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f
        } catch (_: Throwable) {
            0.72f
        }

        return SystemSnapshot(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            wifiConnected = wifi,
            mobileConnected = mobile,
            bluetoothOn = false,
            torchOn = torchEnabled,
            brightness = bright.coerceIn(0.05f, 1f),
            volume = volume
        )
    }

    fun toggleTorch(): Boolean {
        val id = cameraIdWithFlash ?: run {
            torchEnabled = !torchEnabled
            return torchEnabled
        }
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            torchEnabled = !torchEnabled
            cm.setTorchMode(id, torchEnabled)
            torchEnabled
        } catch (_: Throwable) {
            torchEnabled = !torchEnabled
            torchEnabled
        }
    }

    fun setMediaVolume(fraction: Float) {
        try {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val target = (fraction.coerceIn(0f, 1f) * max).toInt()
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: Throwable) {
        }
    }

    fun openSystemSetting(action: String) {
        try {
            val intent = Intent(action).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }
}
