package com.desani.zender.connectivity

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.NetworkInfo
import android.net.wifi.WpsInfo
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Looper
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.PeerDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Module A: Wi-Fi Direct controller using Android WifiP2pManager APIs.
 * Handles peer discovery, connection negotiation, Group Owner / Client role resolution,
 * and exposes Group Owner IP address for TLS socket transfer on port 9443.
 */
@Singleton
class WifiDirectController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val DEFAULT_TRANSFER_PORT = 9443
    }

    private val wifiP2pManager: WifiP2pManager? by lazy {
        context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
    }

    private var channel: WifiP2pManager.Channel? = null
    private var isReceiverRegistered = false

    private val _discoveredPeers = MutableStateFlow<List<PeerDevice>>(emptyList())
    val discoveredPeers: StateFlow<List<PeerDevice>> = _discoveredPeers.asStateFlow()

    private val _connectionInfo = MutableStateFlow<WifiP2pInfo?>(null)
    val connectionInfo: StateFlow<WifiP2pInfo?> = _connectionInfo.asStateFlow()

    private val _statusMessage = MutableStateFlow("Wi-Fi Direct Idle")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val p2pReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION -> {
                    val state = intent.getIntExtra(WifiP2pManager.EXTRA_WIFI_STATE, -1)
                    val enabled = state == WifiP2pManager.WIFI_P2P_STATE_ENABLED
                    _statusMessage.value = if (enabled) {
                        "Wi-Fi Direct Ready"
                    } else {
                        "Wi-Fi Direct Disabled — Please enable Wi-Fi"
                    }
                }

                WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> {
                    val mgr = wifiP2pManager ?: return
                    val ch = channel ?: return
                    mgr.requestPeers(ch) { peerList ->
                        val mapped = peerList.deviceList.map { device ->
                            PeerDevice(
                                deviceId = device.deviceAddress ?: device.deviceName,
                                displayName = device.deviceName.ifBlank { "Android P2P Device" },
                                hostAddress = null,
                                port = DEFAULT_TRANSFER_PORT,
                                connectionMethod = ConnectionMethod.WIFI_DIRECT,
                                signalStrengthLevel = if (device.status == WifiP2pDevice.AVAILABLE) 4 else 2
                            )
                        }
                        _discoveredPeers.value = mapped
                    }
                }

                WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
                    val mgr = wifiP2pManager ?: return
                    val ch = channel ?: return
                    mgr.requestConnectionInfo(ch) { info ->
                        _connectionInfo.value = info
                        if (info?.groupFormed == true) {
                            val role = if (info.isGroupOwner) "Group Owner (Server)" else "Client"
                            val ownerIp = info.groupOwnerAddress?.hostAddress ?: "192.168.49.1"
                            _statusMessage.value = "Wi-Fi Direct Connected ($role) @ $ownerIp:$DEFAULT_TRANSFER_PORT"
                        }
                    }
                }
            }
        }
    }

    fun initializeIfNeeded() {
        if (channel == null && wifiP2pManager != null) {
            channel = wifiP2pManager?.initialize(context, Looper.getMainLooper(), null)
        }
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
                addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
                addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
                addAction(WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(p2pReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(p2pReceiver, filter)
            }
            isReceiverRegistered = true
        }
    }

    @SuppressLint("MissingPermission")
    fun startPeerDiscovery(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        initializeIfNeeded()
        val mgr = wifiP2pManager
        val ch = channel
        if (mgr == null || ch == null) {
            onResult(false, "Wi-Fi Direct hardware is unavailable on this device.")
            return
        }
        mgr.discoverPeers(ch, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                _statusMessage.value = "Scanning for Wi-Fi Direct peers..."
                onResult(true, "Wi-Fi Direct discovery active.")
            }

            override fun onFailure(reasonCode: Int) {
                val reason = mapReasonCode(reasonCode)
                _statusMessage.value = "Wi-Fi Direct discovery failed: $reason"
                onResult(false, reason)
            }
        })
    }

    @SuppressLint("MissingPermission")
    fun connectToPeer(deviceAddress: String, onResult: (Boolean, String) -> Unit) {
        initializeIfNeeded()
        val mgr = wifiP2pManager ?: return onResult(false, "WifiP2pManager unavailable")
        val ch = channel ?: return onResult(false, "WifiP2p Channel uninitialized")

        val config = WifiP2pConfig().apply {
            this.deviceAddress = deviceAddress
            wps.setup = WpsInfo.PBC
        }
        mgr.connect(ch, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                _statusMessage.value = "Negotiating Wi-Fi Direct group with $deviceAddress..."
                onResult(true, "Connection request sent.")
            }

            override fun onFailure(reasonCode: Int) {
                val msg = mapReasonCode(reasonCode)
                _statusMessage.value = "Wi-Fi Direct connect failed: $msg"
                onResult(false, msg)
            }
        })
    }

    @SuppressLint("MissingPermission")
    fun disconnectGroup() {
        val mgr = wifiP2pManager ?: return
        val ch = channel ?: return
        mgr.removeGroup(ch, null)
        _connectionInfo.value = null
        _statusMessage.value = "Wi-Fi Direct Disconnected"
    }

    fun cleanup() {
        if (isReceiverRegistered) {
            runCatching { context.unregisterReceiver(p2pReceiver) }
            isReceiverRegistered = false
        }
    }

    private fun mapReasonCode(reason: Int): String = when (reason) {
        WifiP2pManager.P2P_UNSUPPORTED -> "Wi-Fi Direct is unsupported on this device."
        WifiP2pManager.BUSY -> "Wi-Fi framework is busy; make sure Wi-Fi and Location are enabled."
        WifiP2pManager.ERROR -> "Internal Wi-Fi P2P error."
        else -> "Reason code $reason"
    }
}
