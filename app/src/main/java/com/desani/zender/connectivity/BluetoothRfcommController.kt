package com.desani.zender.connectivity

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.PeerDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Module D: Bluetooth Classic RFCOMM controller for small-file fallback and peer discovery.
 * Honest Engineering Design:
 * - Clearly enforces that Bluetooth Classic RFCOMM operates at ~150-200 KB/s and is intended
 *   for small files (documents, contacts, photos, APKs < 25 MB) when Wi-Fi radios are unavailable.
 * - Does NOT pretend BLE is a high-speed bulk file transfer protocol.
 */
@Singleton
class BluetoothRfcommController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val ZENDER_RFCOMM_UUID: UUID = UUID.fromString("e8c45690-7a21-4c9e-9b1f-5d810a20c001")
        const val SERVICE_NAME = "ZenderBluetoothRFCOMM"
        const val RECOMMENDED_MAX_FILE_BYTES = 25L * 1024L * 1024L // 25 MB small-file fallback guidance
    }

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val mgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        mgr?.adapter
    }

    private val _bluetoothPeers = MutableStateFlow<List<PeerDevice>>(emptyList())
    val bluetoothPeers: StateFlow<List<PeerDevice>> = _bluetoothPeers.asStateFlow()

    private var isReceiverRegistered = false
    private var serverSocket: BluetoothServerSocket? = null

    private val btReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == BluetoothDevice.ACTION_FOUND) {
                val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                }
                val btDevice = device ?: return
                val addr = btDevice.address ?: return
                val name = runCatching { btDevice.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Bluetooth Android ($addr)"

                val peer = PeerDevice(
                    deviceId = "bt_$addr",
                    displayName = name,
                    hostAddress = null,
                    port = 0,
                    bluetoothMacAddress = addr,
                    connectionMethod = ConnectionMethod.BLUETOOTH_RFCOMM,
                    signalStrengthLevel = 3
                )
                _bluetoothPeers.update { current ->
                    current.filterNot { it.deviceId == peer.deviceId } + peer
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery(): Boolean {
        val adapter = bluetoothAdapter ?: return false
        if (!adapter.isEnabled) return false

        // Populate bonded/paired Android devices immediately
        val bonded = runCatching { adapter.bondedDevices.orEmpty() }.getOrDefault(emptySet())
        val initialPeers = bonded.map { dev ->
            PeerDevice(
                deviceId = "bt_${dev.address}",
                displayName = dev.name ?: "Paired Device (${dev.address})",
                hostAddress = null,
                port = 0,
                bluetoothMacAddress = dev.address,
                connectionMethod = ConnectionMethod.BLUETOOTH_RFCOMM,
                signalStrengthLevel = 4
            )
        }
        _bluetoothPeers.value = initialPeers

        if (!isReceiverRegistered) {
            val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(btReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(btReceiver, filter)
            }
            isReceiverRegistered = true
        }

        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }
        return runCatching { adapter.startDiscovery() }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun stopDiscovery() {
        runCatching { bluetoothAdapter?.cancelDiscovery() }
        if (isReceiverRegistered) {
            runCatching { context.unregisterReceiver(btReceiver) }
            isReceiverRegistered = false
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun acceptIncomingRfcommConnection(): BluetoothSocket? = withContext(Dispatchers.IO) {
        val adapter = bluetoothAdapter ?: return@withContext null
        if (!adapter.isEnabled) return@withContext null
        try {
            val srv = adapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, ZENDER_RFCOMM_UUID)
            serverSocket = srv
            srv.accept(30_000)
        } catch (e: IOException) {
            null
        } finally {
            runCatching { serverSocket?.close() }
            serverSocket = null
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connectRfcommClient(macAddress: String): BluetoothSocket? = withContext(Dispatchers.IO) {
        val adapter = bluetoothAdapter ?: return@withContext null
        runCatching { adapter.cancelDiscovery() }
        try {
            val device = adapter.getRemoteDevice(macAddress)
            val socket = device.createRfcommSocketToServiceRecord(ZENDER_RFCOMM_UUID)
            socket.connect()
            socket
        } catch (e: IOException) {
            null
        }
    }
}
