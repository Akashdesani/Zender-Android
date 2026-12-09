package com.desani.zender.navigation

sealed class ZenderScreen(val route: String, val title: String) {
    data object Splash : ZenderScreen("splash", "Splash")
    data object Onboarding : ZenderScreen("onboarding", "Welcome to Zender")
    data object Home : ZenderScreen("home", "Zender Dashboard")
    data object SendFiles : ZenderScreen("send_files", "Select Files to Send")
    data object ReceiveFiles : ZenderScreen("receive_files", "Receive Offline")
    data object NearbyDevices : ZenderScreen("nearby_devices", "Nearby Android Devices")
    data object QrScanner : ZenderScreen("qr_scanner", "Scan Peer QR Code")
    data object QrPairingDisplay : ZenderScreen("qr_pairing_display", "QR Session Pairing")
    data object ConnectionMethodSelector : ZenderScreen("connection_selector", "Offline Connection Method")
    data object TransferQueue : ZenderScreen("transfer_queue", "Transfer Queue")
    data object ActiveTransferProgress : ZenderScreen("active_transfer", "Active Transfer Progress")
    data object TransferCompleted : ZenderScreen("transfer_completed", "Transfer Verified & Complete")
    data object FileManager : ZenderScreen("file_manager", "Zender File Manager")
    data object TransferHistory : ZenderScreen("transfer_history", "Transfer History")
    data object Notifications : ZenderScreen("notifications", "Activity & Security Alerts")
    data object StorageInfo : ZenderScreen("storage_info", "Storage Analyzer")
    data object Settings : ZenderScreen("settings", "Zender Settings")
    data object AboutZender : ZenderScreen("about_zender", "About Zender")
}
