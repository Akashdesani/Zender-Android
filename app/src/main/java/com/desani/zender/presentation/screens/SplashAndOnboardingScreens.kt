package com.desani.zender.presentation.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.desani.zender.presentation.components.ZenderBrandGradientBadge
import com.desani.zender.presentation.theme.DarkBackground
import com.desani.zender.presentation.theme.ZenderBlue
import com.desani.zender.presentation.theme.ZenderBlueLight
import com.desani.zender.presentation.theme.ZenderIndigo
import com.desani.zender.presentation.theme.ZenderPurple
import kotlinx.coroutines.delay

/**
 * Screen 1: Splash Screen with original Zender geometric lightning emblem and developer attribution.
 */
@Composable
fun SplashScreen(
    onboardingCompleted: Boolean,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var startAnim by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.72f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )

    LaunchedEffect(Unit) {
        startAnim = true
        delay(1200L)
        if (onboardingCompleted) {
            onNavigateToHome()
        } else {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkBackground,
                        Color(0xFF131B38),
                        Color(0xFF1E1B4B)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .padding(24.dp)
        ) {
            ZenderBrandGradientBadge(sizeDp = 104)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "ZENDER",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Zero-Internet High-Speed Secure Android File Sharing",
                style = MaterialTheme.typography.bodyLarge,
                color = ZenderBlueLight,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = "Engineered by Akash Desani • TLS 1.3 + SHA-256 Verified",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

private data class OnboardingPageData(
    val title: String,
    val gujaratiSubtitle: String,
    val description: String,
    val icon: ImageVector
)

/**
 * Screen 2: Onboarding Screen with 3 interactive slides explaining offline P2P modes, QR security, and SHA-256 verification.
 */
@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                title = "4 True Offline Transports",
                gujaratiSubtitle = "ઇન્ટરનેટ કે મોબાઇલ ડેટા વિના સુપર-ફાસ્ટ ફાઇલ ટ્રાન્સફર",
                description = "Transfer photos, 4K videos, music, documents, APKs, and entire folders over Wi-Fi Direct (P2P), Local-Only Hotspot, Same Wi-Fi NSD, or Bluetooth Classic small-file fallback.",
                icon = Icons.Default.WifiTethering
            ),
            OnboardingPageData(
                title = "Ephemeral QR Pairing & TLS Pinning",
                gujaratiSubtitle = "સુરક્ષિત QR પેરિંગ અને TLS એન્ક્રિપ્શન",
                description = "Pair instantly using CameraX + ML Kit QR scanning. Zender never exposes Wi-Fi passwords in QR codes and blocks expired or replayed pairing tokens.",
                icon = Icons.Default.QrCodeScanner
            ),
            OnboardingPageData(
                title = "64 KB Chunk Streaming & SHA-256 Integrity",
                gujaratiSubtitle = "મોટી ફાઇલો માટે સ્ટ્રીમિંગ અને SHA-256 સુરક્ષા ચકાસણી",
                description = "Stream multi-gigabyte files without loading them into RAM, pause/resume from verified chunk offsets, and verify every completed file using SHA-256.",
                icon = Icons.Default.Lock
            )
        )
    }

    var currentPage by remember { mutableIntStateOf(0) }
    val activePage = pages[currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZenderBrandGradientBadge(sizeDp = 36)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "ZENDER",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            TextButton(onClick = onFinishOnboarding) {
                Text("Skip")
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(ZenderBlue, ZenderIndigo, ZenderPurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = activePage.icon,
                        contentDescription = activePage.title,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = activePage.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activePage.gujaratiSubtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = activePage.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                pages.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (idx == currentPage) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            Button(
                onClick = {
                    if (currentPage < pages.lastIndex) {
                        currentPage++
                    } else {
                        onFinishOnboarding()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(imageVector = Icons.Default.Bolt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (currentPage < pages.lastIndex) "Next Feature" else "Launch Zender Dashboard",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
