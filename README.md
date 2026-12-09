# ZENDER — Offline High-Speed Secure Android File Sharing

- **Developer & Architect:** Akash Desani
- **Application ID:** `com.desani.zender`
- **Platform:** Native Android Only (`minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`)
- **Language & UI:** 100% Kotlin + Jetpack Compose (Material 3)
- **Architecture:** MVVM + Clean Architecture (`data`, `domain`, `presentation`, `connectivity`, `transfer`, `security`, `database`, `service`, `navigation`, `di`)

---

## 1. Core Architectural Highlights

1. **Four Testable Offline Connectivity Modules (`com.desani.zender.connectivity`)**
   - **A. Wi-Fi Direct (`WifiDirectController.kt`)**: Uses Android `WifiP2pManager` APIs for peer discovery, connection negotiation, Group Owner/Client resolution, and TLS socket transfer on port `9443`.
   - **B. Local-Only Hotspot (`LocalHotspotController.kt`)**: Uses `WifiManager.startLocalOnlyHotspot` and `LocalOnlyHotspotReservation`. Never embeds hotspot passphrases inside QR codes; displays clear step-by-step manual join guidance when Android OS restricts automatic Wi-Fi switching.
   - **C. Existing Local Wi-Fi Network (`LocalNetworkNsdController.kt`)**: Discovers peers over the same local router using Android NSD (`_zender._tcp.`) and establishes authenticated TLS 1.3/1.2 sockets.
   - **D. Bluetooth Classic RFCOMM (`BluetoothRfcommController.kt`)**: Provides small-file fallback (`< 25 MB` recommended) and Bluetooth discovery when Wi-Fi is unavailable. Does not misrepresent BLE as a high-speed bulk transfer protocol.
   - **E. Hardware Capability Detector & Manual Socket Fallback (`ConnectionCapabilityDetector.kt`)**: Inspects real device radios (`FEATURE_WIFI_DIRECT`, `FEATURE_BLUETOOTH`, Location service state, local IPv4 interfaces) and provides a direct IPv4/Port fallback when multicast or P2P discovery is blocked by hardware/OEM rules.

2. **Chunked Binary Transfer Engine (`com.desani.zender.transfer`)**
   - **Versioned Framing (`TransferProtocolFrame.kt`)**: Magic header (`0x5A, 0x4E`), protocol version `0x01`, typed control/data frames, and bounded `64 KB` streaming buffers so multi-gigabyte files never load into RAM.
   - **Resumable Chunk Offsets**: Negotiates verified partial file offsets (`resumeOffsetBytes`) with `RandomAccessFile` seeking only when both peers confirm identical file IDs and expected SHA-256 digests.
   - **End-to-End SHA-256 Verification**: Computes streaming SHA-256 digests before and after transfer; mismatched files are immediately discarded.

3. **Cybersecurity & Ephemeral QR Pairing (`com.desani.zender.security`)**
   - **Ephemeral X.509 Certificate & TLS Pinning (`TlsSocketFactoryProvider.kt`)**: Generates a 2048-bit RSA keypair and self-signed X.509 certificate per installation, pinning the remote peer's SHA-256 certificate fingerprint during TLS handshakes.
   - **Anti-Replay QR Pairing (`QrPayloadCodec.kt` & `SessionTokenManager.kt`)**: Generates 120-second single-use QR pairing payloads scanned via CameraX + ML Kit Barcode Scanning. Rejects malformed, expired, or replayed nonces and requires explicit user confirmation before pairing or receiving files.
   - **Path Traversal & Duplicate Protection (`FileNameSanitizer.kt`)**: Strips `../`, slashes, and control characters, and safely renames duplicate files (`file (1).ext`). Never auto-installs APKs or auto-executes received files.

4. **All 18 Production Jetpack Compose Material 3 Screens**
   1. Splash Screen (`SplashScreen`)
   2. Onboarding (`OnboardingScreen`)
   3. Home Dashboard (`HomeDashboardScreen`)
   4. Send Files (`SendFilesScreen` — multiple files & SAF folder trees)
   5. Receive Files (`ReceiveFilesScreen`)
   6. Nearby Devices (`NearbyDevicesScreen`)
   7. QR Scanner (`QrScannerScreen` — CameraX + ML Kit)
   8. QR Pairing Display (`QrPairingDisplayScreen` — ZXing generator + live countdown)
   9. Connection Method Selector (`ConnectionMethodSelectorScreen`)
   10. Transfer Queue (`TransferQueueScreen`)
   11. Active Transfer Progress (`ActiveTransferProgressScreen`)
   12. Transfer Completed (`TransferCompletedScreen`)
   13. File Manager (`FileManagerScreen`)
   14. Transfer History (`TransferHistoryScreen` — Room persistence)
   15. Notifications (`NotificationsScreen` — English & Gujarati alerts)
   16. Storage Information (`StorageInfoScreen` — `StatFs` analyzer)
   17. Settings (`SettingsScreen` — DataStore + Room sync)
   18. About Zender (`AboutZenderScreen`)

---

## 2. How to Open & Build in Android Studio

1. Extract `Zender_Android_Complete_Project.zip` to a folder on your development machine.
2. Open **Android Studio Ladybug (2024.2.1) or newer**.
3. Click **File -> Open** and select the extracted `Zender` root directory.
4. Ensure your Android Studio Gradle JDK is set to **JDK 17** (**Settings -> Build, Execution, Deployment -> Build Tools -> Gradle -> Gradle JDK -> 17**).
5. Let Android Studio sync Gradle dependencies from Google Maven and Maven Central (if opening via CLI before Android Studio sync, run `gradle wrapper` once or let Android Studio's embedded Gradle distribution download `gradle-8.9-bin.zip`).
6. Connect two physical Android phones (Android 8.0 / API 26 through Android 15 / API 35+) with USB Debugging enabled and click **Run ('app')**, or build the Debug APK from terminal:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
   The generated Debug APK will be output to:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 3. Physical-Device Testing Guide (2+ Android Phones)

> **Important Note on Emulators vs. Physical Devices:**
> Android Emulators virtualize Wi-Fi inside an isolated NAT subnet (`10.0.2.15`) and **do not support hardware Wi-Fi Direct (`WifiP2pManager`), Local-Only Hotspot (`startLocalOnlyHotspot`), Bluetooth Classic RFCOMM radio discovery, or physical Camera QR scanning between two handsets**. Always use at least **two physical Android phones** for the wireless transport scenarios below.

### Scenario A: Wi-Fi Direct (P2P) Connection (Requires 2 Physical Phones)
1. Enable Wi-Fi (and Location service if running Android 8–12) on **Phone A (Receiver)** and **Phone B (Sender)**. Disconnect or turn off mobile data to verify 100% offline operation.
2. On **Phone A**, tap **Receive** on the Home Dashboard. Confirm the status reads `Receiver Active & Ready` on port `9443`.
3. On **Phone B**, tap **Nearby Android Devices -> Scan Peers**. Grant `NEARBY_WIFI_DEVICES` (Android 13+) or `ACCESS_FINE_LOCATION` (Android 8–12) when prompted.
4. Select **Phone A** from the discovered Wi-Fi Direct list and accept the system Wi-Fi Direct invitation on Phone A.

### Scenario B: Local-Only Hotspot Connection (Requires 2 Physical Phones)
1. On **Phone A (Receiver)**, open **Receive -> Start Local-Only Hotspot**.
2. Phone A displays an OS-generated Hotspot SSID and on-screen passphrase (never embedded in the QR code).
3. On **Phone B (Sender)**, open Android System Wi-Fi Settings and join Phone A's Hotspot SSID manually.
4. On Phone A, tap **Show Pairing QR**. On Phone B, tap **Scan QR** and scan Phone A's screen.

### Scenario C: Same Wi-Fi Network via NSD (Physical Phones or Bridged Devices)
1. Connect Phone A and Phone B to the same local Wi-Fi router (even with no internet uplink).
2. Switch both phones to **Same Wi-Fi Network (NSD)** in **Configure Offline Transports**.
3. Tap **Receive** on Phone A (`_zender._tcp.` mDNS service registers automatically) and tap **Nearby Android Devices -> Scan Peers** on Phone B.

### Scenario D: Bluetooth Classic RFCOMM Small-File Fallback (Requires 2 Physical Phones)
1. Turn on Bluetooth on both phones and select **Bluetooth Classic (Small File Fallback)** in **Offline Connection Methods**.
2. Grant `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, and `BLUETOOTH_ADVERTISE` (Android 12+).
3. Select a small document or photo (`< 25 MB`) and transfer over RFCOMM when Wi-Fi is disabled.

### Scenario E: QR Pairing & Replay/Expiry Rejection (Requires Physical Camera or Manual Token Paste)
1. On Phone A, open **My QR Code**. Observe the 120-second countdown timer and SHA-256 TLS certificate fingerprint.
2. On Phone B, open **Scan QR** and scan Phone A's QR code. Verify the **Confirm Secure Peer Pairing** dialog requires explicit user confirmation.
3. Attempt to scan the same QR code a second time without refreshing — verify Zender rejects it with the bilingual English/Gujarati anti-replay error message.

### Scenario F: Small & Multi-Gigabyte File Streaming + Interrupted Connection Resume
1. On Phone B, open **Send Files -> Pick Multiple Files** and select both small images and a large video (`> 500 MB`).
2. Start the transfer and observe live `64 KB` chunk progress, transfer speed (`MB/s`), and ETA on **Active Transfer Telemetry** and the **Foreground Service Notification**.
3. Tap **Pause** (or toggle Wi-Fi briefly to simulate connection loss) at ~40%, then tap **Resume** and confirm streaming resumes from the last verified chunk offset rather than restarting from 0%.

### Scenario G: Permission Denial & SHA-256 Hash Verification
1. Deny `CAMERA` or `NEARBY_WIFI_DEVICES` when prompted — verify Zender displays a clear bilingual English/Gujarati recovery banner and never crashes.
2. When a transfer completes, open **Transfer Verified & Complete** or **Transfer History** and confirm the 64-character SHA-256 checksum matches the source file.


## 4. Build APK with GitHub Actions

1. Create a GitHub repository (for example, `Zender-Android`).
2. Upload the **contents of this Zender folder** to the repository root (so `app/`, `gradle/`, `build.gradle.kts`, and `.github/` are at the root).
3. Push the files to the `main` branch. The workflow at `.github/workflows/android-apk.yml` runs automatically. You can also start it from **Actions → Zender Android APK Build → Run workflow**.
4. Open the completed workflow run and download **Zender-debug-apk** from the Artifacts section.
5. Extract the artifact ZIP; it contains `app-debug.apk`. Transfer it to your Android phone and install it. You may need to allow installation from that file manager/browser.

**CI note:** This workflow installs Gradle 8.9 directly and deliberately does not use `./gradlew`, because the supplied `gradle/wrapper/gradle-wrapper.jar` is only a 205-byte bootstrap stub, not the official Gradle wrapper JAR. The workflow builds a debug APK; it is not a Play Store-signed release APK. Build/test failures, if any, will appear in the GitHub Actions logs.
#   Z e n d e r - A n d r o i d  
 