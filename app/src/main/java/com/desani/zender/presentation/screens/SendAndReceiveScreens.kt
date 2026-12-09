package com.desani.zender.presentation.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.desani.zender.connectivity.LocalHotspotController
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.FileCategory
import com.desani.zender.domain.model.PeerDevice
import com.desani.zender.domain.model.TransferFileItem
import com.desani.zender.presentation.components.FormatUtils
import com.desani.zender.presentation.components.ZenderTopBar
import com.desani.zender.presentation.theme.ZenderSuccessGreen

/**
 * Screen 4: Send Files Screen
 * Supports:
 * - Multiple file selection across Photos, Videos, Music, Documents, APKs, and arbitrary files via SAF `OpenMultipleDocuments`
 * - Whole-folder selection via Android SAF `OpenDocumentTree`
 * - Displays filename, MIME type, size, category, and relative path
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SendFilesScreen(
    selectedFiles: List<TransferFileItem>,
    connectedPeer: PeerDevice?,
    onFilesPicked: (List<Uri>) -> Unit,
    onFolderPicked: (Uri) -> Unit,
    onRemoveFile: (String) -> Unit,
    onClearAll: () -> Unit,
    onSelectPeerClick: () -> Unit,
    onStartTransferClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var activeMimeFilter by remember { mutableStateOf<FileCategory?>(null) }

    val multiFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onFilesPicked(uris)
        }
    }

    val folderTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            onFolderPicked(treeUri)
        }
    }

    val displayedFiles = remember(selectedFiles, activeMimeFilter) {
        if (activeMimeFilter == null) selectedFiles
        else selectedFiles.filter { it.category == activeMimeFilter }
    }

    val totalBytes = remember(selectedFiles) { selectedFiles.sumOf { it.sizeBytes } }

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Select Files to Send",
                subtitle = "${selectedFiles.size} file(s) • ${FormatUtils.formatFileSize(totalBytes)}",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // SAF Picker Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { multiFilePickerLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Multiple Files")
                }
                OutlinedButton(
                    onClick = { folderTreeLauncher.launch(null) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Folder (SAF)")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick MIME-type picker shortcuts
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssistChip(
                    onClick = { multiFilePickerLauncher.launch(arrayOf("image/*")) },
                    label = { Text("+ Photos") },
                    leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) }
                )
                AssistChip(
                    onClick = { multiFilePickerLauncher.launch(arrayOf("video/*")) },
                    label = { Text("+ Videos") },
                    leadingIcon = { Icon(Icons.Default.VideoFile, contentDescription = null) }
                )
                AssistChip(
                    onClick = { multiFilePickerLauncher.launch(arrayOf("audio/*")) },
                    label = { Text("+ Music") },
                    leadingIcon = { Icon(Icons.Default.AudioFile, contentDescription = null) }
                )
                AssistChip(
                    onClick = { multiFilePickerLauncher.launch(arrayOf("application/pdf", "text/*", "application/*")) },
                    label = { Text("+ Docs & APKs") },
                    leadingIcon = { Icon(Icons.Default.Android, contentDescription = null) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Chips
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = activeMimeFilter == null,
                    onClick = { activeMimeFilter = null },
                    label = { Text("All (${selectedFiles.size})") }
                )
                FileCategory.entries.forEach { cat ->
                    val count = selectedFiles.count { it.category == cat }
                    if (count > 0) {
                        FilterChip(
                            selected = activeMimeFilter == cat,
                            onClick = { activeMimeFilter = if (activeMimeFilter == cat) null else cat },
                            label = { Text("${cat.title} ($count)") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (displayedFiles.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No Files Selected Yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Use 'Pick Multiple Files' or 'Pick Folder (SAF)' above to select photos, videos, music, documents, APKs, or folders. Zender streams files in 64 KB chunks without loading large files into RAM.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(displayedFiles, key = { it.id }) { item ->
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
                                    Text(item.sanitizedFileName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${FormatUtils.formatFileSize(item.sizeBytes)} • ${item.mimeType} • ${item.category.title}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.relativePath.isNotEmpty()) {
                                        Text(
                                            text = "Folder Path: ${item.relativePath}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(onClick = { onRemoveFile(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove file")
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (connectedPeer != null) {
                                    "Target Peer: ${connectedPeer.displayName}"
                                } else {
                                    "No Peer Connected Yet"
                                },
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = connectedPeer?.let { "${it.connectionMethod.displayName} (${it.hostAddress ?: "P2P"})" }
                                    ?: "Pair via Nearby Devices or QR code before sending",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onSelectPeerClick) {
                            Text(if (connectedPeer == null) "Select Peer" else "Change")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedFiles.isNotEmpty()) {
                            OutlinedButton(onClick = onClearAll) {
                                Text("Clear")
                            }
                        }
                        Button(
                            onClick = {
                                if (connectedPeer == null) {
                                    onSelectPeerClick()
                                } else {
                                    onStartTransferClick()
                                }
                            },
                            enabled = selectedFiles.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (connectedPeer == null) "Choose Peer & Send (${selectedFiles.size})"
                                else "Start Secure Transfer (${selectedFiles.size})"
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 5: Receive Files Screen
 * Starts the authenticated TLS receiver socket listener, registers NSD service,
 * optionally starts Local-Only Hotspot with clear manual join instructions,
 * and links directly to QR Pairing Display.
 */
@Composable
fun ReceiveFilesScreen(
    deviceName: String,
    selectedMethod: ConnectionMethod,
    isReceiverRunning: Boolean,
    localIpAddress: String?,
    hotspotState: LocalHotspotController.HotspotSessionState,
    tlsCertFingerprint: String,
    onStartReceiveServer: () -> Unit,
    onStopReceiveServer: () -> Unit,
    onStartLocalHotspot: () -> Unit,
    onShowQrPairingClick: () -> Unit,
    onChangeMethodClick: () -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(Unit) {
        if (!isReceiverRunning) {
            onStartReceiveServer()
        }
    }

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Receive Files Offline",
                subtitle = "TLS 1.3 Server Listening on Port 9443",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Radar,
                                contentDescription = null,
                                tint = if (isReceiverRunning) ZenderSuccessGreen else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isReceiverRunning) "Receiver Active & Ready" else "Receiver Stopped",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Device Name: $deviceName • ફાઇલ મેળવવા માટે તૈયાર",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Active Mode: ${selectedMethod.displayName}", fontWeight = FontWeight.SemiBold)
                        Text("Local Socket Endpoint: ${localIpAddress ?: "192.168.49.1"}:9443")
                        Text(
                            text = "Pinned TLS SHA-256: ${tlsCertFingerprint.take(32)}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onShowQrPairingClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.QrCode, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Show Pairing QR")
                            }
                            OutlinedButton(
                                onClick = onChangeMethodClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Switch Transport")
                            }
                        }
                    }
                }
            }

            // Local-Only Hotspot Manual Guidance Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Local-Only Hotspot Mode (Zero Router Required)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (hotspotState.isActive) {
                            Text("Hotspot SSID: ${hotspotState.ssid}", fontWeight = FontWeight.Bold)
                            Text("On-Screen Passphrase (Never in QR): ${hotspotState.displayOnlyPassphrase}")
                            Text("Gateway Socket: ${hotspotState.hostGatewayIp}:${hotspotState.port}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = hotspotState.manualJoinInstructions,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "When no shared Wi-Fi router is available and Wi-Fi Direct is restricted, start an Android Local-Only Hotspot. The sender phone joins the displayed SSID manually in Android Wi-Fi settings and scans your Zender QR code.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!hotspotState.errorMessage.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = hotspotState.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = onStartLocalHotspot) {
                                Text("Start Local-Only Hotspot")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Security Guarantee: Incoming files require your explicit confirmation, are checked against path traversal, verified via SHA-256 before saving, and APKs are never auto-installed.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
