package com.desani.zender.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.desani.zender.presentation.components.IncomingFileOfferDialog
import com.desani.zender.presentation.components.QrPairingConfirmationDialog
import com.desani.zender.presentation.screens.AboutZenderScreen
import com.desani.zender.presentation.screens.ActiveTransferProgressScreen
import com.desani.zender.presentation.screens.ConnectionMethodSelectorScreen
import com.desani.zender.presentation.screens.FileManagerScreen
import com.desani.zender.presentation.screens.HomeDashboardScreen
import com.desani.zender.presentation.screens.NearbyDevicesScreen
import com.desani.zender.presentation.screens.NotificationsScreen
import com.desani.zender.presentation.screens.OnboardingScreen
import com.desani.zender.presentation.screens.QrPairingDisplayScreen
import com.desani.zender.presentation.screens.QrScannerScreen
import com.desani.zender.presentation.screens.ReceiveFilesScreen
import com.desani.zender.presentation.screens.SendFilesScreen
import com.desani.zender.presentation.screens.SettingsScreen
import com.desani.zender.presentation.screens.SplashScreen
import com.desani.zender.presentation.screens.StorageInfoScreen
import com.desani.zender.presentation.screens.TransferCompletedScreen
import com.desani.zender.presentation.screens.TransferHistoryScreen
import com.desani.zender.presentation.screens.TransferQueueScreen
import com.desani.zender.presentation.viewmodel.ZenderMainViewModel

@Composable
fun ZenderNavHost(
    navController: NavHostController,
    viewModel: ZenderMainViewModel
) {
    val settings by viewModel.settings.collectAsState()
    val selectedMethod by viewModel.selectedMethod.collectAsState()
    val connectedPeer by viewModel.connectedPeer.collectAsState()
    val discoveredPeers by viewModel.discoveredPeers.collectAsState()
    val recentHistory by viewModel.transferHistory.collectAsState()
    val pairedDevices by viewModel.pairedDevices.collectAsState()
    val storageQuota by viewModel.storageQuota.collectAsState()
    val capabilityReport by viewModel.capabilityReport.collectAsState()
    val activeQueue by viewModel.activeQueue.collectAsState()
    val overallSpeed by viewModel.overallSpeedBytesPerSec.collectAsState()
    val selectedSendFiles by viewModel.selectedSendFiles.collectAsState()
    val receivedFiles by viewModel.receivedFilesList.collectAsState()
    val hotspotState by viewModel.hotspotState.collectAsState()
    val wifiDirectStatus by viewModel.wifiDirectStatus.collectAsState()
    val isReceiverActive by viewModel.isReceiverActive.collectAsState()
    val activeQrPayload by viewModel.activeQrPayload.collectAsState()
    val qrCandidate by viewModel.scannedQrConfirmationCandidate.collectAsState()
    val incomingOffer by viewModel.pendingIncomingOffer.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val bannerError by viewModel.activeBannerError.collectAsState()

    // Global security confirmation dialogs
    QrPairingConfirmationDialog(
        candidate = qrCandidate,
        onConfirm = { payload ->
            viewModel.confirmScannedQrPairing(payload)
            navController.navigate(ZenderScreen.SendFiles.route) {
                launchSingleTop = true
            }
        },
        onReject = { viewModel.rejectScannedQrPairing() }
    )

    IncomingFileOfferDialog(offer = incomingOffer)

    NavHost(
        navController = navController,
        startDestination = ZenderScreen.Splash.route
    ) {
        composable(ZenderScreen.Splash.route) {
            SplashScreen(
                onboardingCompleted = settings.onboardingCompleted,
                onNavigateToOnboarding = {
                    navController.navigate(ZenderScreen.Onboarding.route) {
                        popUpTo(ZenderScreen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(ZenderScreen.Home.route) {
                        popUpTo(ZenderScreen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(ZenderScreen.Onboarding.route) {
            OnboardingScreen(
                onFinishOnboarding = {
                    viewModel.completeOnboarding()
                    navController.navigate(ZenderScreen.Home.route) {
                        popUpTo(ZenderScreen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(ZenderScreen.Home.route) {
            HomeDashboardScreen(
                deviceName = settings.deviceDisplayName,
                selectedMethod = selectedMethod,
                connectedPeer = connectedPeer,
                discoveredPeers = discoveredPeers,
                recentHistory = recentHistory,
                storageQuota = storageQuota,
                capabilityReport = capabilityReport,
                activeQueueCount = activeQueue.count { !it.status.isTerminal },
                unreadNotificationCount = notifications.count { !it.isRead },
                activeBannerError = bannerError,
                onDismissError = { viewModel.dismissBannerError() },
                onSendClick = { navController.navigate(ZenderScreen.SendFiles.route) },
                onReceiveClick = { navController.navigate(ZenderScreen.ReceiveFiles.route) },
                onNearbyDevicesClick = { navController.navigate(ZenderScreen.NearbyDevices.route) },
                onQrScannerClick = { navController.navigate(ZenderScreen.QrScanner.route) },
                onQrDisplayClick = {
                    viewModel.generateNewQrPairingSession()
                    navController.navigate(ZenderScreen.QrPairingDisplay.route)
                },
                onConnectionMethodSelectorClick = {
                    navController.navigate(ZenderScreen.ConnectionMethodSelector.route)
                },
                onTransferQueueClick = { navController.navigate(ZenderScreen.TransferQueue.route) },
                onFileManagerClick = {
                    viewModel.refreshStorageAndCapabilities()
                    navController.navigate(ZenderScreen.FileManager.route)
                },
                onHistoryClick = { navController.navigate(ZenderScreen.TransferHistory.route) },
                onNotificationsClick = { navController.navigate(ZenderScreen.Notifications.route) },
                onStorageInfoClick = {
                    viewModel.refreshStorageAndCapabilities()
                    navController.navigate(ZenderScreen.StorageInfo.route)
                },
                onSettingsClick = { navController.navigate(ZenderScreen.Settings.route) },
                onAboutClick = { navController.navigate(ZenderScreen.AboutZender.route) }
            )
        }

        composable(ZenderScreen.SendFiles.route) {
            SendFilesScreen(
                selectedFiles = selectedSendFiles,
                connectedPeer = connectedPeer,
                onFilesPicked = { viewModel.onFilesSelectedFromSaf(it) },
                onFolderPicked = { viewModel.onFolderSelectedFromSaf(it) },
                onRemoveFile = { viewModel.removeSelectedFile(it) },
                onClearAll = { viewModel.clearSelectedFiles() },
                onSelectPeerClick = { navController.navigate(ZenderScreen.NearbyDevices.route) },
                onStartTransferClick = {
                    viewModel.enqueueAndStartTransfer {
                        navController.navigate(ZenderScreen.ActiveTransferProgress.route)
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.ReceiveFiles.route) {
            ReceiveFilesScreen(
                deviceName = settings.deviceDisplayName,
                selectedMethod = selectedMethod,
                isReceiverRunning = isReceiverActive,
                localIpAddress = capabilityReport.localIpAddress,
                hotspotState = hotspotState,
                tlsCertFingerprint = viewModel.getLocalTlsFingerprint(),
                onStartReceiveServer = { viewModel.startReceiveMode() },
                onStopReceiveServer = { viewModel.stopReceiveMode() },
                onStartLocalHotspot = {
                    viewModel.selectConnectionMethod(com.desani.zender.domain.model.ConnectionMethod.LOCAL_HOTSPOT)
                    viewModel.startOfflineDiscovery()
                },
                onShowQrPairingClick = {
                    viewModel.generateNewQrPairingSession()
                    navController.navigate(ZenderScreen.QrPairingDisplay.route)
                },
                onChangeMethodClick = {
                    navController.navigate(ZenderScreen.ConnectionMethodSelector.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.NearbyDevices.route) {
            val reqPerms = viewModel.permissionManager.getRequiredPermissionsForMethod(selectedMethod)
            val granted = viewModel.permissionManager.arePermissionsGranted(reqPerms)
            NearbyDevicesScreen(
                selectedMethod = selectedMethod,
                discoveredPeers = discoveredPeers,
                connectedPeer = connectedPeer,
                pairedHistory = pairedDevices,
                wifiDirectStatus = wifiDirectStatus,
                requiredPermissions = reqPerms,
                arePermissionsGranted = granted,
                onRequestDiscovery = { viewModel.startOfflineDiscovery() },
                onConnectPeer = { peer ->
                    viewModel.connectToDiscoveredPeer(peer)
                    navController.popBackStack()
                },
                onManualConnectPeer = { name, ip, port ->
                    viewModel.connectManualIpPeer(name, ip, port)
                    navController.popBackStack()
                },
                onOpenQrScanner = { navController.navigate(ZenderScreen.QrScanner.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.QrScanner.route) {
            val camPerms = viewModel.permissionManager.getQrCameraPermissions()
            val camGranted = viewModel.permissionManager.arePermissionsGranted(camPerms)
            QrScannerScreen(
                isCameraPermissionGranted = camGranted,
                cameraPermissions = camPerms,
                onQrCodeDetected = { rawQr -> viewModel.onRawQrCodeScanned(rawQr) },
                onPermissionResult = { viewModel.refreshStorageAndCapabilities() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.QrPairingDisplay.route) {
            QrPairingDisplayScreen(
                payload = activeQrPayload,
                onRegenerateQr = { viewModel.generateNewQrPairingSession() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.ConnectionMethodSelector.route) {
            ConnectionMethodSelectorScreen(
                selectedMethod = selectedMethod,
                capabilityReport = capabilityReport,
                onSelectMethod = { viewModel.selectConnectionMethod(it) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.TransferQueue.route) {
            TransferQueueScreen(
                queueItems = activeQueue,
                overallSpeedBytesPerSec = overallSpeed,
                onPauseItem = { viewModel.pauseTransfer(it) },
                onResumeItem = { viewModel.resumeTransfer(it) },
                onCancelItem = { viewModel.cancelTransfer(it) },
                onClearCompleted = { viewModel.clearCompletedQueue() },
                onOpenActiveProgressClick = {
                    navController.navigate(ZenderScreen.ActiveTransferProgress.route)
                },
                onOpenCompletedSummaryClick = {
                    navController.navigate(ZenderScreen.TransferCompleted.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.ActiveTransferProgress.route) {
            ActiveTransferProgressScreen(
                queueItems = activeQueue,
                overallSpeedBytesPerSec = overallSpeed,
                onPauseItem = { viewModel.pauseTransfer(it) },
                onResumeItem = { viewModel.resumeTransfer(it) },
                onCancelItem = { viewModel.cancelTransfer(it) },
                onViewCompletedClick = {
                    navController.navigate(ZenderScreen.TransferCompleted.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.TransferCompleted.route) {
            TransferCompletedScreen(
                queueItems = activeQueue,
                recentHistory = recentHistory,
                onOpenFileManagerClick = {
                    viewModel.refreshStorageAndCapabilities()
                    navController.navigate(ZenderScreen.FileManager.route)
                },
                onBackHomeClick = {
                    navController.navigate(ZenderScreen.Home.route) {
                        popUpTo(ZenderScreen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(ZenderScreen.FileManager.route) {
            FileManagerScreen(
                receivedFiles = receivedFiles,
                downloadDirectoryPath = storageQuota.downloadDirectoryPath,
                onRefreshFiles = { viewModel.refreshStorageAndCapabilities() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.TransferHistory.route) {
            TransferHistoryScreen(
                historyList = recentHistory,
                onClearHistoryClick = { viewModel.clearAllHistory() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.Notifications.route) {
            NotificationsScreen(
                notifications = notifications,
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onClearAll = { viewModel.clearNotifications() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.StorageInfo.route) {
            StorageInfoScreen(
                storageQuota = storageQuota,
                onRefreshClick = { viewModel.refreshStorageAndCapabilities() },
                onOpenFileManagerClick = { navController.navigate(ZenderScreen.FileManager.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.Settings.route) {
            SettingsScreen(
                settings = settings,
                onUpdateDeviceName = { viewModel.updateDeviceName(it) },
                onUpdateTheme = { viewModel.updateThemeMode(it) },
                onUpdateAutoAccept = { viewModel.updateAutoAccept(it) },
                onUpdateSoundVibration = { s, v -> viewModel.updateSoundAndVibration(s, v) },
                onUpdateTransferLimits = { mb, conc -> viewModel.updateTransferLimits(mb, conc) },
                onUpdateBilingualErrors = { viewModel.updateBilingualErrors(it) },
                onClearHistory = { viewModel.clearAllHistory() },
                onOpenAboutClick = { navController.navigate(ZenderScreen.AboutZender.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ZenderScreen.AboutZender.route) {
            AboutZenderScreen(
                localTlsFingerprint = viewModel.getLocalTlsFingerprint(),
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
