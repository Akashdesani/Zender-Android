package com.desani.zender.presentation.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.desani.zender.database.entity.TransferHistoryEntity
import com.desani.zender.domain.model.FileCategory
import com.desani.zender.domain.model.TransferFileItem
import com.desani.zender.domain.model.TransferStatus
import com.desani.zender.presentation.components.FormatUtils
import com.desani.zender.presentation.components.ZenderTopBar
import com.desani.zender.presentation.theme.ZenderSuccessGreen

/**
 * Screen 10: Transfer Queue Screen
 * Displays all queued, active, paused, completed, and failed items with per-item
 * Pause, Resume (from verified chunk offset), Cancel, and Retry actions.
 */
@Composable
fun TransferQueueScreen(
    queueItems: List<TransferFileItem>,
    overallSpeedBytesPerSec: Long,
    onPauseItem: (String) -> Unit,
    onResumeItem: (String) -> Unit,
    onCancelItem: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onOpenActiveProgressClick: () -> Unit,
    onOpenCompletedSummaryClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Transfer Queue (${queueItems.size})",
                subtitle = "Live Throughput: ${FormatUtils.formatSpeed(overallSpeedBytesPerSec)}",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onClearCompleted) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Completed")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenActiveProgressClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live Telemetry")
                }
                OutlinedButton(
                    onClick = onOpenCompletedSummaryClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHA-256 Summary")
                }
            }

            if (queueItems.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "Your transfer queue is empty. Select files from 'Send Files' to start streaming chunks over an offline peer connection.",
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(queueItems, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.sanitizedFileName, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${item.status.englishLabel} (${item.status.gujaratiLabel}) • ${item.progressPercent}%",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row {
                                        if (item.status == TransferStatus.IN_PROGRESS) {
                                            IconButton(onClick = { onPauseItem(item.id) }) {
                                                Icon(Icons.Default.Pause, contentDescription = "Pause")
                                            }
                                        }
                                        if (item.status == TransferStatus.PAUSED || item.status == TransferStatus.FAILED) {
                                            IconButton(onClick = { onResumeItem(item.id) }) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
                                            }
                                        }
                                        if (!item.status.isTerminal) {
                                            IconButton(onClick = { onCancelItem(item.id) }) {
                                                Icon(Icons.Default.Cancel, contentDescription = "Cancel")
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { item.progressPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${FormatUtils.formatFileSize(item.bytesTransferred)} / ${FormatUtils.formatFileSize(item.sizeBytes)}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        text = "${FormatUtils.formatSpeed(item.speedBytesPerSec)} • ${FormatUtils.formatEta(item.etaSeconds)}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                if (!item.errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = item.errorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 11: Active Transfer Progress Screen
 * Real-time chunked streaming telemetry showing speed, bytes transferred, percentage,
 * estimated remaining time, and SHA-256 verification status.
 */
@Composable
fun ActiveTransferProgressScreen(
    queueItems: List<TransferFileItem>,
    overallSpeedBytesPerSec: Long,
    onPauseItem: (String) -> Unit,
    onResumeItem: (String) -> Unit,
    onCancelItem: (String) -> Unit,
    onViewCompletedClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val totalBytes = remember(queueItems) { queueItems.sumOf { it.sizeBytes }.coerceAtLeast(1L) }
    val transferredBytes = remember(queueItems) { queueItems.sumOf { it.bytesTransferred } }
    val overallPercent = ((transferredBytes.toDouble() / totalBytes.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    val remainingBytes = (totalBytes - transferredBytes).coerceAtLeast(0L)
    val overallEtaSec = if (overallSpeedBytesPerSec > 0L) remainingBytes / overallSpeedBytesPerSec else -1L

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Active Transfer Telemetry",
                subtitle = "64 KB Bounded Chunk Stream • TLS 1.3 Encrypted",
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
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "$overallPercent% Completed",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${FormatUtils.formatFileSize(transferredBytes)} of ${FormatUtils.formatFileSize(totalBytes)} streamed",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { overallPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Speed: ${FormatUtils.formatSpeed(overallSpeedBytesPerSec)}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "ETA: ${FormatUtils.formatEta(overallEtaSec)}",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            items(queueItems, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.sanitizedFileName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${item.status.englishLabel} • ${FormatUtils.formatFileSize(item.bytesTransferred)} / ${FormatUtils.formatFileSize(item.sizeBytes)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                if (item.status == TransferStatus.IN_PROGRESS) {
                                    OutlinedButton(onClick = { onPauseItem(item.id) }) {
                                        Text("Pause")
                                    }
                                } else if (item.status == TransferStatus.PAUSED) {
                                    Button(onClick = { onResumeItem(item.id) }) {
                                        Text("Resume")
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                if (!item.status.isTerminal) {
                                    OutlinedButton(onClick = { onCancelItem(item.id) }) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onViewCompletedClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View SHA-256 Verification Report")
                }
            }
        }
    }
}

/**
 * Screen 12: Transfer Completed Screen
 * Displays SHA-256 cryptographic verification certificates for every completed file.
 */
@Composable
fun TransferCompletedScreen(
    queueItems: List<TransferFileItem>,
    recentHistory: List<TransferHistoryEntity>,
    onOpenFileManagerClick: () -> Unit,
    onBackHomeClick: () -> Unit
) {
    val completedItems = remember(queueItems) {
        queueItems.filter { it.status == TransferStatus.COMPLETED }
    }

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Transfer Verified & Complete",
                subtitle = "End-to-End SHA-256 Checksum Integrity Report",
                onBackClick = onBackHomeClick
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "SHA-256 Verified",
                            tint = ZenderSuccessGreen,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "SHA-256 Integrity Verified",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "તમામ ફાઇલોની SHA-256 સુરક્ષા ચકાસણી સફળતાપૂર્વક પૂર્ણ થઈ છે.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onOpenFileManagerClick) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open File Manager")
                            }
                            OutlinedButton(onClick = onBackHomeClick) {
                                Text("Back to Dashboard")
                            }
                        }
                    }
                }
            }

            if (completedItems.isNotEmpty()) {
                items(completedItems, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(item.sanitizedFileName, fontWeight = FontWeight.Bold)
                            Text("Size: ${FormatUtils.formatFileSize(item.sizeBytes)} • Avg Speed: ${FormatUtils.formatSpeed(item.speedBytesPerSec)}")
                            Text(
                                text = "Verified SHA-256: ${item.sha256Checksum ?: "Verified"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZenderSuccessGreen
                            )
                        }
                    }
                }
            } else {
                items(recentHistory.take(5), key = { it.sessionId }) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(record.fileName, fontWeight = FontWeight.Bold)
                            Text("${record.direction} • ${FormatUtils.formatFileSize(record.fileSizeBytes)} • ${record.peerDeviceName}")
                            Text(
                                text = "SHA-256: ${record.sha256Checksum}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZenderSuccessGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 13: File Manager Screen
 * Browses received Zender files by category (Photos, Videos, Music, Documents, APKs, Archives).
 * Enforces security requirement: NO automatic APK installation or automatic file execution.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FileManagerScreen(
    receivedFiles: List<TransferFileItem>,
    downloadDirectoryPath: String,
    onRefreshFiles: () -> Unit,
    onBackClick: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<FileCategory?>(null) }
    val filtered = remember(receivedFiles, selectedCategory) {
        if (selectedCategory == null) receivedFiles
        else receivedFiles.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Zender File Manager",
                subtitle = downloadDirectoryPath,
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onRefreshFiles) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh files")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All (${receivedFiles.size})") }
                )
                FileCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.title) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("No Received Files in This Category", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Files received into $downloadDirectoryPath appear here after passing SHA-256 verification. Duplicate filenames are safely renamed automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { file ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(file.sanitizedFileName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${FormatUtils.formatFileSize(file.sizeBytes)} • ${file.mimeType} • ${file.category.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (file.category == FileCategory.APPS_APK) {
                                    Text(
                                        text = "Security Policy: Automatic APK installation is disabled. Inspect checksum before installing manually.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 14: Transfer History Screen
 * Displays Room-persisted TransferHistory records with direction, filename, size, timestamps,
 * status, peer device name, SHA-256 checksum, and connection method.
 */
@Composable
fun TransferHistoryScreen(
    historyList: List<TransferHistoryEntity>,
    onClearHistoryClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            ZenderTopBar(
                title = "Transfer History (${historyList.size})",
                subtitle = "Room Database Audit Log & SHA-256 Checksums",
                onBackClick = onBackClick,
                actions = {
                    if (historyList.isNotEmpty()) {
                        IconButton(onClick = onClearHistoryClick) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all history")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (historyList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "No transfer history records stored in Room database yet.",
                            modifier = Modifier.padding(18.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(historyList, key = { it.sessionId }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.fileName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = item.status,
                                    color = if (item.status == "COMPLETED") ZenderSuccessGreen else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "${item.direction} • ${FormatUtils.formatFileSize(item.fileSizeBytes)} • ${item.connectionMethod}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Peer: ${item.peerDeviceName} • ${FormatUtils.formatTimestamp(item.startedAtMillis)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.sha256Checksum.isNotBlank()) {
                                Text(
                                    text = "SHA-256: ${item.sha256Checksum}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!item.failureReason.isNullOrBlank()) {
                                Text(
                                    text = "Note: ${item.failureReason}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
