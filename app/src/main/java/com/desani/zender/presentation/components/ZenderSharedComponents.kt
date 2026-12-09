package com.desani.zender.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.desani.zender.domain.model.QrPairingPayload
import com.desani.zender.presentation.theme.ZenderBlue
import com.desani.zender.presentation.theme.ZenderErrorRed
import com.desani.zender.presentation.theme.ZenderIndigo
import com.desani.zender.presentation.theme.ZenderPurple
import com.desani.zender.transfer.TransferEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenderTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.semantics { contentDescription = "Navigate back" }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun ZenderBrandGradientBadge(sizeDp: Int = 56) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ZenderBlue, ZenderIndigo, ZenderPurple)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = "Zender Emblem",
            tint = Color.White,
            modifier = Modifier.size((sizeDp * 0.6f).dp)
        )
    }
}

@Composable
fun BilingualErrorBanner(
    errorMessage: String?,
    onDismiss: () -> Unit
) {
    if (errorMessage.isNullOrBlank()) return
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ZenderErrorRed.copy(alpha = 0.16f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Error Alert",
                tint = ZenderErrorRed,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss error",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QrPairingConfirmationDialog(
    candidate: QrPairingPayload?,
    onConfirm: (QrPairingPayload) -> Unit,
    onReject: () -> Unit
) {
    val payload = candidate ?: return
    AlertDialog(
        onDismissRequest = onReject,
        icon = {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Verify Peer Identity",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Confirm Secure Peer Pairing")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Peer Name: ${payload.peerDisplayName}", fontWeight = FontWeight.Bold)
                Text("Method: ${payload.connectionMethod.displayName}")
                Text("Endpoint: ${payload.hostAddress}:${payload.port}")
                Text(
                    text = "TLS Cert SHA-256:\n${payload.tlsCertSha256Fingerprint.chunked(16).joinToString(" ")}",
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "શું તમે આ ઉપકરણ સાથે સુરક્ષિત ઓફલાઇન ફાઇલ ટ્રાન્સફર માટે જોડાવા માંગો છો?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(payload) }) {
                Text("Trust & Connect")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onReject) {
                Text("Reject")
            }
        }
    )
}

@Composable
fun IncomingFileOfferDialog(
    offer: TransferEngine.IncomingOfferRequest?
) {
    val req = offer ?: return
    AlertDialog(
        onDismissRequest = { req.responseCallback(false) },
        icon = {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Incoming File Request",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Incoming File Transfer Request")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("From: ${req.peerName}", fontWeight = FontWeight.Bold)
                Text("File: ${req.fileName}")
                Text("Size: ${FormatUtils.formatFileSize(req.fileSizeBytes)} (${req.mimeType})")
                Text(
                    text = "Expected SHA-256:\n${req.expectedSha256.take(32)}...",
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = "Zender never downloads or executes files without your explicit confirmation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = { req.responseCallback(true) }) {
                Text("Accept & Verify")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = { req.responseCallback(false) }) {
                Text("Decline")
            }
        }
    )
}
