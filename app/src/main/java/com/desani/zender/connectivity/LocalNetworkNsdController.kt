package com.desani.zender.connectivity

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.PeerDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Module C: Existing Local Wi-Fi Network discovery using Android NSD (mDNS/DNS-SD)
 * with service type "_zender._tcp." for authenticated TLS socket transfers.
 */
@Singleton
class LocalNetworkNsdController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val SERVICE_TYPE = "_zender._tcp."
        const val SERVICE_NAME_PREFIX = "ZenderPeer_"
    }

    private val nsdManager: NsdManager? by lazy {
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    }

    private val _nsdPeers = MutableStateFlow<List<PeerDevice>>(emptyList())
    val nsdPeers: StateFlow<List<PeerDevice>> = _nsdPeers.asStateFlow()

    private val _isRegistered = MutableStateFlow(false)
    val isRegistered: StateFlow<Boolean> = _isRegistered.asStateFlow()

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var localServiceName: String? = null

    fun registerLocalService(displayName: String, port: Int, certFingerprintPrefix: String) {
        if (_isRegistered.value) return
        val mgr = nsdManager ?: return
        val cleanName = displayName.replace(Regex("[^A-Za-z0-9_-]"), "").take(18).ifEmpty { "Android" }
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = "${SERVICE_NAME_PREFIX}${cleanName}_${certFingerprintPrefix.take(6)}"
            serviceType = SERVICE_TYPE
            setPort(port)
        }

        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo?) {
                localServiceName = info?.serviceName
                _isRegistered.value = true
            }

            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                _isRegistered.value = false
            }

            override fun onServiceUnregistered(arg0: NsdServiceInfo?) {
                _isRegistered.value = false
            }

            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit
        }
        registrationListener = listener
        runCatching {
            mgr.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    fun startDiscovery() {
        val mgr = nsdManager ?: return
        stopDiscovery()

        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String?) = Unit

            override fun onServiceFound(service: NsdServiceInfo?) {
                val info = service ?: return
                if (!info.serviceType.contains("_zender._tcp")) return
                if (info.serviceName == localServiceName) return

                @Suppress("DEPRECATION")
                mgr.resolveService(info, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit

                    override fun onServiceResolved(resolvedInfo: NsdServiceInfo?) {
                        val resolved = resolvedInfo ?: return
                        @Suppress("DEPRECATION")
                        val hostIp = resolved.host?.hostAddress ?: return
                        val peerName = resolved.serviceName
                            .removePrefix(SERVICE_NAME_PREFIX)
                            .substringBeforeLast('_')
                            .ifBlank { resolved.serviceName }

                        val peer = PeerDevice(
                            deviceId = "nsd_${hostIp}_${resolved.port}",
                            displayName = peerName,
                            hostAddress = hostIp,
                            port = resolved.port,
                            connectionMethod = ConnectionMethod.LOCAL_WIFI_NSD,
                            signalStrengthLevel = 4
                        )
                        _nsdPeers.update { current ->
                            (current.filterNot { it.deviceId == peer.deviceId } + peer)
                        }
                    }
                })
            }

            override fun onServiceLost(service: NsdServiceInfo?) {
                val lostName = service?.serviceName ?: return
                _nsdPeers.update { list -> list.filterNot { lostName.contains(it.displayName) } }
            }

            override fun onDiscoveryStopped(serviceType: String?) = Unit

            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {
                stopDiscovery()
            }

            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) = Unit
        }

        discoveryListener = listener
        runCatching {
            mgr.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    fun stopDiscovery() {
        val mgr = nsdManager ?: return
        discoveryListener?.let {
            runCatching { mgr.stopServiceDiscovery(it) }
        }
        discoveryListener = null
    }

    fun unregisterService() {
        val mgr = nsdManager ?: return
        registrationListener?.let {
            runCatching { mgr.unregisterService(it) }
        }
        registrationListener = null
        _isRegistered.value = false
    }
}
