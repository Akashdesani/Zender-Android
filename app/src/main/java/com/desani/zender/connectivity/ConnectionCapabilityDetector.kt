package com.desani.zender.connectivity

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.DeviceCapabilityReport
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.Inet4Address
import java.net.NetworkInterface
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Inspects real hardware features, active radios, and OS version limitations.
 * Never claims every Android device supports every connection method; provides clear
 * hardware capability diagnostics and a manual IP/QR fallback recommendation.
 */
@Singleton
class ConnectionCapabilityDetector @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun inspectCapabilities(): DeviceCapabilityReport {
        val pm = context.packageManager
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        val hasWifiDirectFeature = pm.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)
        val isWifiEnabled = wifiManager?.isWifiEnabled == true
        val isLocalHotspotSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            pm.hasSystemFeature(PackageManager.FEATURE_WIFI)

        val localIp = resolveActiveLocalIpv4Address()
        val isNsdAvailable = isWifiEnabled && !localIp.isNullOrBlank()

        val hasBluetoothFeature = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
        val isBluetoothEnabled = bluetoothManager?.adapter?.isEnabled == true
        val hasCamera = pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

        val isLocationEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locationManager?.isLocationEnabled == true
        } else {
            locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        }

        val notes = mutableListOf<String>()
        if (!hasWifiDirectFeature) {
            notes.add("Wi-Fi Direct (P2P) hardware feature is not declared by this device firmware. Use Same Wi-Fi Network (NSD) or Local-Only Hotspot.")
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && !isLocationEnabled) {
            notes.add("Android ${Build.VERSION.RELEASE} requires system Location mode to be turned ON for Wi-Fi Direct and Local-Only Hotspot discovery.")
        }
        notes.add("Local-Only Hotspot generates an OS-managed SSID/passphrase. Android restricts silent background Wi-Fi switching on some OEMs, so the peer may join manually via system Wi-Fi settings before scanning the Zender QR code.")
        notes.add("Bluetooth Classic (RFCOMM) is restricted to small-file fallback (< 25 MB recommended) due to ~180 KB/s physical bandwidth limits.")

        val recommended = when {
            isNsdAvailable -> ConnectionMethod.LOCAL_WIFI_NSD
            hasWifiDirectFeature && isWifiEnabled -> ConnectionMethod.WIFI_DIRECT
            isLocalHotspotSupported -> ConnectionMethod.LOCAL_HOTSPOT
            else -> ConnectionMethod.BLUETOOTH_RFCOMM
        }

        return DeviceCapabilityReport(
            sdkInt = Build.VERSION.SDK_INT,
            isWifiDirectSupported = hasWifiDirectFeature,
            isWifiEnabled = isWifiEnabled,
            isLocalHotspotSupported = isLocalHotspotSupported,
            isNsdLocalWifiAvailable = isNsdAvailable,
            isBluetoothSupported = hasBluetoothFeature,
            isBluetoothEnabled = isBluetoothEnabled,
            isCameraAvailable = hasCamera,
            isLocationServiceEnabled = isLocationEnabled,
            localIpAddress = localIp,
            recommendedMethod = recommended,
            hardwareLimitationNotes = notes
        )
    }

    fun resolveActiveLocalIpv4Address(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            for (nif in interfaces) {
                if (!nif.isUp || nif.isLoopback) continue
                val name = nif.name.lowercase()
                if (!name.startsWith("wlan") && !name.startsWith("p2p") && !name.startsWith("ap") && !name.startsWith("eth")) {
                    continue
                }
                for (addr in nif.inetAddresses) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}
