package com.desani.zender.presentation.screens

import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.desani.zender.database.entity.PairedDeviceEntity
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.DeviceCapabilityReport
import com.desani.zender.domain.model.PeerDevice
import com.desani.zender.domain.model.QrPairingPayload
import com.desani.zender.presentation.components.FormatUtils
import com.desani.zender.presentation.components.ZenderTopBar
import com.desani.zender.presentation.theme.ZenderSuccessGreen
import com.desani.zender.security.QrPayloadCodec
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

/**
 * Screen 6: Nearby Devices Screen
 * Requests feature-specific permissions only when needed, scans for real peers over
 * Wi-Fi Direct, NSD Local Wi-Fi, or Bluetooth Classic, and provides a clear Manual IP/Port
 * connection fallback when automatic broadcast discovery is blocked by hardware/AP isolation.
 */
@Composable
fun NearbyDevicesScreen(
    selectedMethod: ConnectionMethod,
    discoveredPeers: List<PeerDevice>,
    connectedPeer: PeerDevice?,
    pairedHistory: List<PairedDeviceEntity>,
    wifiDirectStatus: String,
    requiredPermissions: List<String>,
    arePermissionsGranted: Boolean,
    onRequestDiscovery: () -> Unit,
    onConnectPeer: (PeerDevice) -> Unit,
    onManualConnectPeer: (String, String, String) -> Unit,
    onOpenQrScanner: () -> Unit,
    onBackClick: () -> Unit
) {
    var manualName by remember { mutableStateOf("Zender Peer") }
    var manualIp by remember { mutableStateOf("192.168.49.1") }
    var manualPort by remember { mutableStateOf("9443") }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        onRequestDiscovery()
    }

    LaunchedEffect(selectedMethod) {
        if (arePermissionsGranted) {
            onRequestDiscovery()
        }
    }

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Nearby Android Devices",
                subtitle = "${selectedMethod.displayName} • $wifiDirectStatus",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!arePermissionsGranted && requiredPermissions.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Nearby Discovery Permission Required",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Zender requests permissions only when you open peer discovery. Grant ${requiredPermissions.joinToString { it.substringAfterLast('.') }} to discover nearby offline phones.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { permLauncher.launch(requiredPermissions.toTypedArray()) }) {
                                Text("Grant Nearby Permission")
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (arePermissionsGranted || requiredPermissions.isEmpty()) {
                                onRequestDiscovery()
                            } else {
                                permLauncher.launch(requiredPermissions.toTypedArray())
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan Peers")
                    }
                    OutlinedButton(
                        onClick = onOpenQrScanner,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pair via QR")
                    }
                }
            }

            item {
                Text(
                    text = "Live Discovered Peers (${discoveredPeers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (discoveredPeers.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Searching for offline peers...",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Make sure the second phone has Zender open on the 'Receive' screen. If automatic broadcast discovery is blocked by your router or OEM battery policy, use QR Pairing or the Manual Socket Fallback below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(discoveredPeers, key = { it.deviceId }) { peer ->
                    val isConnected = connectedPeer?.deviceId == peer.deviceId
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(peer.displayName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${peer.connectionMethod.displayName} • ${peer.hostAddress ?: peer.bluetoothMacAddress ?: "Wi-Fi P2P"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onConnectPeer(peer) },
                                enabled = !isConnected
                            ) {
                                Text(if (isConnected) "Selected" else "Connect")
                            }
                        }
                    }
                }
            }

            // Manual Connection Fallback (Requirement 2E)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Manual IPv4 / Port Socket Fallback",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "When multicast NSD or Wi-Fi Direct auto-discovery is unsupported by device firmware, enter the IP address shown on the receiving phone's screen:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = manualName,
                            onValueChange = { manualName = it },
                            label = { Text("Peer Nickname") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = manualIp,
                                onValueChange = { manualIp = it },
                                label = { Text("Receiver Local IPv4") },
                                modifier = Modifier.weight(2f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = manualPort,
                                onValueChange = { manualPort = it },
                                label = { Text("Port") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onManualConnectPeer(manualName, manualIp, manualPort) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Connect via Manual TLS Endpoint")
                        }
                    }
                }
            }

            if (pairedHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "Previously Verified Peers (${pairedHistory.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(pairedHistory, key = { it.deviceId }) { saved ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(saved.displayName, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Last Method: ${saved.lastConnectionMethod} • Pinned SHA-256: ${saved.tlsCertFingerprintSha256.take(18)}...",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

/**
 * Screen 7: QR Scanner Screen using CameraX + ML Kit Barcode Scanning.
 * Validates QR payload, expiry, session nonce, and requires user confirmation before pairing.
 */
@Composable
fun QrScannerScreen(
    isCameraPermissionGranted: Boolean,
    cameraPermissions: List<String>,
    onQrCodeDetected: (String) -> Unit,
    onPermissionResult: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var manualQrInput by remember { mutableStateOf("") }
    var hasEmittedScan by remember { mutableStateOf(false) }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onPermissionResult()
    }

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Scan Peer QR Code",
                subtitle = "CameraX + ML Kit • Ephemeral Session Verifier",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!isCameraPermissionGranted) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Camera Permission Required for QR Scanning",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Zender requests CAMERA permission only when scanning a peer's QR pairing code.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { cameraPermLauncher.launch(cameraPermissions.toTypedArray()) }) {
                            Text("Grant Camera Permission")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
                    DisposableEffect(Unit) {
                        onDispose { cameraExecutor.shutdown() }
                    }

                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val options = BarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                                    .build()
                                val scanner = BarcodeScanning.getClient(options)

                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()

                                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                    @SuppressLint("UnsafeOptInUsageError")
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null && !hasEmittedScan) {
                                        val inputImage = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )
                                        scanner.process(inputImage)
                                            .addOnSuccessListener { barcodes ->
                                                for (barcode in barcodes) {
                                                    val raw = barcode.rawValue
                                                    if (!raw.isNullOrBlank() && raw.startsWith("ZENDER_PAIR_V1:")) {
                                                        hasEmittedScan = true
                                                        onQrCodeDetected(raw)
                                                        break
                                                    }
                                                }
                                            }
                                            .addOnCompleteListener {
                                                imageProxy.close()
                                            }
                                    } else {
                                        imageProxy.close()
                                    }
                                }

                                runCatching {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        analysis
                                    )
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        }
                    )
                }
            }

            // Paste/Inspect QR token fallback for accessibility & testing
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Verify QR Payload String Manually",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = manualQrInput,
                        onValueChange = { manualQrInput = it },
                        label = { Text("Paste ZENDER_PAIR_V1:... payload") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                hasEmittedScan = false
                                onQrCodeDetected(manualQrInput)
                            },
                            enabled = manualQrInput.isNotBlank()
                        ) {
                            Text("Validate & Pair")
                        }
                        OutlinedButton(onClick = { hasEmittedScan = false }) {
                            Text("Reset Camera Lock")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 8: QR Pairing Display Screen
 * Generates a short-lived (120s) QR code containing protocol version, session identifier,
 * challenge nonce, and pinned TLS certificate SHA-256 fingerprint — never exposing passwords.
 */
@Composable
fun QrPairingDisplayScreen(
    payload: QrPairingPayload?,
    onRegenerateQr: () -> Unit,
    onBackClick: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(payload) {
        if (payload == null) {
            onRegenerateQr()
        }
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val currentPayload = payload
    val encodedQr = remember(currentPayload) {
        currentPayload?.let { QrPayloadCodec.encode(it) } ?: ""
    }
    val qrBitmap = remember(encodedQr) {
        FormatUtils.generateQrCodeBitmap(encodedQr, 640)
    }

    val remainingSeconds = if (currentPayload != null) {
        ((currentPayload.expiresAtEpochMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    } else 0L

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "QR Session Pairing",
                subtitle = "Short-Lived Ephemeral Pairing • Zero Passwords in QR",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (qrBitmap != null && remainingSeconds > 0L) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Zender Ephemeral Pairing QR Code",
                                modifier = Modifier.size(240.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier.size(240.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("QR Session Expired — Tap Refresh Below")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (remainingSeconds > 0L) {
                                "Expires in ${remainingSeconds}s (Single-Use Anti-Replay Session)"
                            } else {
                                "Session Expired"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingSeconds > 20L) ZenderSuccessGreen else MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRegenerateQr) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Fresh QR Session")
                        }
                    }
                }
            }

            if (currentPayload != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Embedded Security Metadata", fontWeight = FontWeight.Bold)
                            }
                            Text("Protocol Version: v${currentPayload.protocolVersion}")
                            Text("Session ID: ${currentPayload.sessionId.take(20)}...")
                            Text("Peer Identity: ${currentPayload.peerDisplayName}")
                            Text("Transport: ${currentPayload.connectionMethod.displayName}")
                            Text("Endpoint: ${currentPayload.hostAddress}:${currentPayload.port}")
                            Text(
                                text = "TLS Cert SHA-256: ${currentPayload.tlsCertSha256Fingerprint}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 9: Connection Method Selector Screen
 * Lets user inspect hardware capability diagnostics and choose between:
 * A. Wi-Fi Direct (P2P)
 * B. Local-Only Hotspot
 * C. Existing Same Wi-Fi Network (NSD)
 * D. Bluetooth Classic RFCOMM (Small-File Fallback)
 */
@Composable
fun ConnectionMethodSelectorScreen(
    selectedMethod: ConnectionMethod,
    capabilityReport: DeviceCapabilityReport,
    onSelectMethod: (ConnectionMethod) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Offline Connection Methods",
                subtitle = "Hardware Capability Detector & Transport Selector",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(ConnectionMethod.entries) { method ->
                val isSupported = when (method) {
                    ConnectionMethod.WIFI_DIRECT -> capabilityReport.isWifiDirectSupported
                    ConnectionMethod.LOCAL_HOTSPOT -> capabilityReport.isLocalHotspotSupported
                    ConnectionMethod.LOCAL_WIFI_NSD -> true
                    ConnectionMethod.BLUETOOTH_RFCOMM -> capabilityReport.isBluetoothSupported
                }
                val isSelected = selectedMethod == method

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectMethod(method) },
                            enabled = isSupported
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(method.displayName, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = method.maxSpeedLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = method.gujaratiName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = when (method) {
                                    ConnectionMethod.WIFI_DIRECT ->
                                        "Direct P2P socket over Android WifiP2pManager. No router or internet needed."
                                    ConnectionMethod.LOCAL_HOTSPOT ->
                                        "Uses WifiManager.startLocalOnlyHotspot. Second phone joins SSID manually and pairs via QR."
                                    ConnectionMethod.LOCAL_WIFI_NSD ->
                                        "Discovers peers on the same local Wi-Fi router via mDNS (_zender._tcp) with TLS pinning."
                                    ConnectionMethod.BLUETOOTH_RFCOMM ->
                                        "Small-file fallback (< 25 MB) via Bluetooth Classic RFCOMM sockets. BLE is never misrepresented as bulk transfer."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (!isSupported) {
                                Text(
                                    text = "Not supported by this Android device hardware.",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Device Hardware Capability Report (API ${capabilityReport.sdkInt})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        capabilityReport.hardwareLimitationNotes.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
