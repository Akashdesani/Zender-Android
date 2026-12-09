package com.desani.zender.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.desani.zender.data.repository.StorageSafRepository
import com.desani.zender.database.entity.TransferHistoryEntity
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.DeviceCapabilityReport
import com.desani.zender.domain.model.PeerDevice
import com.desani.zender.presentation.components.BilingualErrorBanner
import com.desani.zender.presentation.components.FormatUtils
import com.desani.zender.presentation.components.ZenderBrandGradientBadge
import com.desani.zender.presentation.theme.ZenderBlue
import com.desani.zender.presentation.theme.ZenderIndigo
import com.desani.zender.presentation.theme.ZenderPurple
import com.desani.zender.presentation.theme.ZenderSuccessGreen

/**
 * Screen 3: Home Dashboard Screen
 * Features:
 * - Large Send and Receive primary hero actions
 * - Nearby devices section with live connection status
 * - Quick QR Connect (Scan QR & Display QR)
 * - Supported offline methods selector pills
 * - Active queue shortcut
 * - Recent transfers with SHA-256 verification badge
 * - Storage usage summary card
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    deviceName: String,
    selectedMethod: ConnectionMethod,
    connectedPeer: PeerDevice?,
    discoveredPeers: List<PeerDevice>,
    recentHistory: List<TransferHistoryEntity>,
    storageQuota: StorageSafRepository.StorageQuotaBreakdown,
    capabilityReport: DeviceCapabilityReport,
    activeQueueCount: Int,
    unreadNotificationCount: Int,
    activeBannerError: String?,
    onDismissError: () -> Unit,
    onSendClick: () -> Unit,
    onReceiveClick: () -> Unit,
    onNearbyDevicesClick: () -> Unit,
    onQrScannerClick: () -> Unit,
    onQrDisplayClick: () -> Unit,
    onConnectionMethodSelectorClick: () -> Unit,
    onTransferQueueClick: () -> Unit,
    onFileManagerClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onStorageInfoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZenderBrandGradientBadge(sizeDp = 42)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ZENDER",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "$deviceName • Offline Ready",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTransferQueueClick) {
                        BadgedBox(
                            badge = {
                                if (activeQueueCount > 0) {
                                    Badge { Text(activeQueueCount.toString()) }
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.SwapVert, contentDescription = "Transfer Queue")
                        }
                    }
                    IconButton(onClick = onNotificationsClick) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationCount > 0) {
                                    Badge { Text(unreadNotificationCount.toString()) }
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = "Notifications")
                        }
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = onAboutClick) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "About Zender")
                    }
                }
            }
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
                BilingualErrorBanner(
                    errorMessage = activeBannerError,
                    onDismiss = onDismissError
                )
            }

            // 1. Large Send and Receive Hero Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(142.dp)
                            .clickable(onClick = onSendClick),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(listOf(ZenderBlue, ZenderIndigo))
                                )
                                .padding(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Send Files",
                                        tint = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        text = "SEND FILES",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "ફાઇલો મોકલો • SAF & Folders",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(142.dp)
                            .clickable(onClick = onReceiveClick),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(listOf(ZenderIndigo, ZenderPurple))
                                )
                                .padding(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Receive Files",
                                        tint = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        text = "RECEIVE",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "ફાઇલો મેળવો • TLS Verified",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Quick QR Connect & Connection Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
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
                                        "Connected: ${connectedPeer.displayName}"
                                    } else {
                                        "Connection Status: Ready (${selectedMethod.displayName})"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (connectedPeer != null) {
                                        "Endpoint: ${connectedPeer.hostAddress ?: "P2P"}:${connectedPeer.port} • TLS 1.3 Pinned"
                                    } else {
                                        "Local IP: ${capabilityReport.localIpAddress ?: "Offline P2P Mode"} • Zero Internet Required"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "TLS Verified",
                                tint = if (connectedPeer != null) ZenderSuccessGreen else MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onQrScannerClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan QR")
                            }
                            OutlinedButton(
                                onClick = onQrDisplayClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.QrCode, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("My QR Code")
                            }
                        }
                    }
                }
            }

            // 3. Supported Offline Methods Selector Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Supported Offline Transports",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = onConnectionMethodSelectorClick) {
                                Text("Configure")
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AssistChip(
                                onClick = onConnectionMethodSelectorClick,
                                label = {
                                    Text(
                                        "Wi-Fi Direct: ${if (capabilityReport.isWifiDirectSupported) "Supported" else "N/A"}"
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.WifiTethering, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                            AssistChip(
                                onClick = onConnectionMethodSelectorClick,
                                label = {
                                    Text(
                                        "Local Hotspot: ${if (capabilityReport.isLocalHotspotSupported) "Supported" else "N/A"}"
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Router, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                            AssistChip(
                                onClick = onConnectionMethodSelectorClick,
                                label = { Text("Same Wi-Fi NSD") },
                                leadingIcon = {
                                    Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                            AssistChip(
                                onClick = onConnectionMethodSelectorClick,
                                label = { Text("Bluetooth RFCOMM Fallback") },
                                leadingIcon = {
                                    Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                        }
                    }
                }
            }

            // 4. Nearby Devices Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Radar,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nearby Android Devices (${discoveredPeers.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = onNearbyDevicesClick) {
                                Text("Scan & Pair")
                            }
                        }

                        if (discoveredPeers.isEmpty()) {
                            Text(
                                text = "No offline peers discovered yet. Tap 'Scan & Pair' or use Quick QR Connect to pair with another Android phone.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            discoveredPeers.take(3).forEach { peer ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(peer.displayName, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${peer.connectionMethod.displayName} • ${peer.hostAddress ?: "P2P Direct"}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AssistChip(
                                        onClick = onNearbyDevicesClick,
                                        label = { Text("Connect") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Storage Usage & File Manager Quick Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onStorageInfoClick),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Device Storage & Zender Downloads",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = onFileManagerClick) {
                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Files")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { storageQuota.usedFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Free: ${FormatUtils.formatFileSize(storageQuota.availableBytes)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Zender Files: ${storageQuota.zenderFileCount} (${FormatUtils.formatFileSize(storageQuota.zenderDownloadedBytes)})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 6. Recent Transfers Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recent Verified Transfers",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = onHistoryClick) {
                        Text("View All")
                    }
                }
            }

            if (recentHistory.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "No transfer history yet. Files you send or receive offline with SHA-256 checksum verification will appear here.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(recentHistory.take(4), key = { it.sessionId }) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onHistoryClick),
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
                                Text(record.fileName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${record.direction} • ${FormatUtils.formatFileSize(record.fileSizeBytes)} • ${record.peerDeviceName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "SHA-256: ${record.sha256Checksum.take(16)}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = record.status,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (record.status == "COMPLETED") ZenderSuccessGreen else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
