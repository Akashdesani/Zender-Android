package com.desani.zender.security

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.desani.zender.domain.model.ConnectionMethod
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Context-aware Android runtime permission manager.
 * Requests permissions ONLY when a specific feature needs them, handling API 26 to API 37+ differences:
 * - NEARBY_WIFI_DEVICES on Android 13+ (API 33+)
 * - ACCESS_FINE_LOCATION on Android 8-12 (or when LocalOnlyHotspot requires location on specific OEMs)
 * - BLUETOOTH_SCAN, BLUETOOTH_CONNECT, BLUETOOTH_ADVERTISE on Android 12+ (API 31+)
 * - Legacy BLUETOOTH/BLUETOOTH_ADMIN on API <= 30
 * - CAMERA only when opening the QR code scanner
 * - POST_NOTIFICATIONS on Android 13+ for Foreground Service progress notifications
 * - Android 17 (API 37+) ACCESS_LOCAL_NETWORK when targeting API 37+
 * - Never requests broad MANAGE_EXTERNAL_STORAGE; uses SAF & MediaStore.
 */
@Singleton
class ZenderPermissionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val PERMISSION_ACCESS_LOCAL_NETWORK_API37 = "android.permission.ACCESS_LOCAL_NETWORK"
    }

    fun getRequiredPermissionsForMethod(method: ConnectionMethod): List<String> {
        val perms = mutableListOf<String>()
        when (method) {
            ConnectionMethod.WIFI_DIRECT,
            ConnectionMethod.LOCAL_HOTSPOT -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
                }
                // Location is required on API <= 32, and still required by startLocalOnlyHotspot on many Android 13+ devices
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || method == ConnectionMethod.LOCAL_HOTSPOT) {
                    perms.add(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                if (Build.VERSION.SDK_INT >= 37) {
                    perms.add(PERMISSION_ACCESS_LOCAL_NETWORK_API37)
                }
            }

            ConnectionMethod.LOCAL_WIFI_NSD -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
                }
                if (Build.VERSION.SDK_INT >= 37) {
                    perms.add(PERMISSION_ACCESS_LOCAL_NETWORK_API37)
                }
            }

            ConnectionMethod.BLUETOOTH_RFCOMM -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    perms.add(Manifest.permission.BLUETOOTH_SCAN)
                    perms.add(Manifest.permission.BLUETOOTH_CONNECT)
                    perms.add(Manifest.permission.BLUETOOTH_ADVERTISE)
                } else {
                    perms.add(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
        }
        return perms.distinct()
    }

    fun getQrCameraPermissions(): List<String> = listOf(Manifest.permission.CAMERA)

    fun getNotificationPermissions(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }
    }

    fun arePermissionsGranted(permissions: List<String>): Boolean {
        return permissions.all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun getMissingPermissions(permissions: List<String>): List<String> {
        return permissions.filter { perm ->
            ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED
        }
    }
}
