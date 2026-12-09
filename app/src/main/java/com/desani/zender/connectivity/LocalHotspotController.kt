package com.desani.zender.connectivity

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Module B: Local-Only Hotspot controller using WifiManager.startLocalOnlyHotspot
 * and LocalOnlyHotspotReservation.
 * Note on Security & OS Restrictions:
 * - Never embeds hotspot passwords in QR codes.
 * - Explains manual joining steps clearly so the user on the peer device can connect
 *   to the displayed SSID in Android Wi-Fi settings and then scan the Zender QR code
 *   for authenticated TLS socket pairing.
 */
@Singleton
class LocalHotspotController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val capabilityDetector: ConnectionCapabilityDetector
) {

    data class HotspotSessionState(
        val isActive: Boolean = false,
        val ssid: String? = null,
        val displayOnlyPassphrase: String? = null,
        val hostGatewayIp: String = "192.168.43.1",
        val port: Int = WifiDirectController.DEFAULT_TRANSFER_PORT,
        val manualJoinInstructions: String = "",
        val errorMessage: String? = null
    )

    private val wifiManager: WifiManager? by lazy {
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    }

    private var activeReservation: WifiManager.LocalOnlyHotspotReservation? = null

    private val _hotspotState = MutableStateFlow(HotspotSessionState())
    val hotspotState: StateFlow<HotspotSessionState> = _hotspotState.asStateFlow()

    @SuppressLint("MissingPermission")
    fun startLocalHotspot() {
        if (activeReservation != null) return
        val mgr = wifiManager
        if (mgr == null) {
            _hotspotState.value = HotspotSessionState(
                isActive = false,
                errorMessage = "WifiManager service unavailable on this device."
            )
            return
        }

        try {
            mgr.startLocalOnlyHotspot(
                object : WifiManager.LocalOnlyHotspotCallback() {
                    override fun onStarted(reservation: WifiManager.LocalOnlyHotspotReservation?) {
                        super.onStarted(reservation)
                        activeReservation = reservation
                        @Suppress("DEPRECATION")
                        val config = reservation?.wifiConfiguration
                        val ssid = config?.SSID?.trim('"') ?: "AndroidShare_Zender"
                        val pass = config?.preSharedKey?.trim('"') ?: "See System Hotspot Settings"
                        val gatewayIp = capabilityDetector.resolveActiveLocalIpv4Address() ?: "192.168.43.1"

                        _hotspotState.value = HotspotSessionState(
                            isActive = true,
                            ssid = ssid,
                            displayOnlyPassphrase = pass,
                            hostGatewayIp = gatewayIp,
                            port = WifiDirectController.DEFAULT_TRANSFER_PORT,
                            manualJoinInstructions = """1. On the second phone, open Android Wi-Fi Settings and join SSID '$ssid' using the on-screen passphrase (never embedded in QR).
2. Once connected to the local hotspot, scan the Zender QR code or enter $gatewayIp:${WifiDirectController.DEFAULT_TRANSFER_PORT}."""
                        )
                    }

                    override fun onStopped() {
                        super.onStopped()
                        activeReservation = null
                        _hotspotState.value = HotspotSessionState(isActive = false)
                    }

                    override fun onFailed(reason: Int) {
                        super.onFailed(reason)
                        activeReservation = null
                        val reasonMsg = when (reason) {
                            ERROR_NO_CHANNEL -> "No wireless channel available. Turn off standard tethering first."
                            ERROR_GENERIC -> "Generic OS restriction starting LocalOnlyHotspot. Ensure Location is ON."
                            ERROR_INCOMPATIBLE_MODE -> "Incompatible Wi-Fi mode: disable active Wi-Fi Direct or Tethering first."
                            ERROR_TETHERING_DISALLOWED -> "Hotspot tethering is disallowed by device policy."
                            else -> "Hotspot error code $reason"
                        }
                        _hotspotState.value = HotspotSessionState(
                            isActive = false,
                            errorMessage = reasonMsg
                        )
                    }
                },
                Handler(Looper.getMainLooper())
            )
        } catch (e: SecurityException) {
            _hotspotState.value = HotspotSessionState(
                isActive = false,
                errorMessage = "Permission denied for Local-Only Hotspot (NEARBY_WIFI_DEVICES / ACCESS_FINE_LOCATION required)."
            )
        } catch (e: Exception) {
            _hotspotState.value = HotspotSessionState(
                isActive = false,
                errorMessage = "Could not start Local-Only Hotspot: ${e.message}"
            )
        }
    }

    fun stopLocalHotspot() {
        try {
            activeReservation?.close()
        } catch (_: Exception) {
        } finally {
            activeReservation = null
            _hotspotState.value = HotspotSessionState(isActive = false)
        }
    }
}
