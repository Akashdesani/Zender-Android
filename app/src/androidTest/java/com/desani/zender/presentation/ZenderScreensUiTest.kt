package com.desani.zender.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.desani.zender.data.repository.StorageSafRepository
import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.DeviceCapabilityReport
import com.desani.zender.presentation.screens.AboutZenderScreen
import com.desani.zender.presentation.screens.ConnectionMethodSelectorScreen
import com.desani.zender.presentation.screens.HomeDashboardScreen
import com.desani.zender.presentation.theme.ZenderTheme
import org.junit.Rule
import org.junit.Test

class ZenderScreensUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleCapabilityReport = DeviceCapabilityReport(
        sdkInt = 35,
        isWifiDirectSupported = true,
        isWifiEnabled = true,
        isLocalHotspotSupported = true,
        isNsdLocalWifiAvailable = true,
        isBluetoothSupported = true,
        isBluetoothEnabled = true,
        isCameraAvailable = true,
        isLocationServiceEnabled = true,
        localIpAddress = "192.168.1.42",
        recommendedMethod = ConnectionMethod.WIFI_DIRECT,
        hardwareLimitationNotes = listOf("Wi-Fi Direct Ready")
    )

    @Test
    fun homeDashboardDisplaysPrimarySendReceiveAndQrActions() {
        composeTestRule.setContent {
            ZenderTheme(themeMode = "DARK") {
                HomeDashboardScreen(
                    deviceName = "Akash Pixel",
                    selectedMethod = ConnectionMethod.WIFI_DIRECT,
                    connectedPeer = null,
                    discoveredPeers = emptyList(),
                    recentHistory = emptyList(),
                    storageQuota = StorageSafRepository.StorageQuotaBreakdown(
                        totalBytes = 128_000_000_000L,
                        usedBytes = 64_000_000_000L,
                        availableBytes = 64_000_000_000L,
                        zenderDownloadedBytes = 512_000_000L,
                        zenderFileCount = 12,
                        downloadDirectoryPath = "/storage/emulated/0/Download/Zender"
                    ),
                    capabilityReport = sampleCapabilityReport,
                    activeQueueCount = 0,
                    unreadNotificationCount = 1,
                    activeBannerError = null,
                    onDismissError = {},
                    onSendClick = {},
                    onReceiveClick = {},
                    onNearbyDevicesClick = {},
                    onQrScannerClick = {},
                    onQrDisplayClick = {},
                    onConnectionMethodSelectorClick = {},
                    onTransferQueueClick = {},
                    onFileManagerClick = {},
                    onHistoryClick = {},
                    onNotificationsClick = {},
                    onStorageInfoClick = {},
                    onSettingsClick = {},
                    onAboutClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("SEND FILES").assertIsDisplayed()
        composeTestRule.onNodeWithText("RECEIVE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Scan QR").assertIsDisplayed()
        composeTestRule.onNodeWithText("My QR Code").assertIsDisplayed()
    }

    @Test
    fun connectionSelectorDisplaysAllFourOfflineTransports() {
        composeTestRule.setContent {
            ZenderTheme(themeMode = "DARK") {
                ConnectionMethodSelectorScreen(
                    selectedMethod = ConnectionMethod.WIFI_DIRECT,
                    capabilityReport = sampleCapabilityReport,
                    onSelectMethod = {},
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Wi-Fi Direct (P2P)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Local-Only Hotspot").assertIsDisplayed()
        composeTestRule.onNodeWithText("Same Wi-Fi Network (NSD)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bluetooth Classic (Small File Fallback)").assertIsDisplayed()
    }

    @Test
    fun aboutZenderScreenDisplaysDeveloperAttribution() {
        composeTestRule.setContent {
            ZenderTheme(themeMode = "DARK") {
                AboutZenderScreen(
                    localTlsFingerprint = "a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f90",
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ZENDER v1.0.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Lead Architect & Developer: Akash Desani").assertIsDisplayed()
    }
}
