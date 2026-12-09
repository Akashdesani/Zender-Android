package com.desani.zender.domain.model

enum class ZenderErrorCode(
    val englishMessage: String,
    val gujaratiMessage: String,
    val recoverySuggestion: String
) {
    WIFI_DISABLED(
        englishMessage = "Wi-Fi is turned off. Please enable Wi-Fi to start high-speed offline discovery.",
        gujaratiMessage = "વાઇ-ફાઇ બંધ છે. ઝડપી ઓફલાઇન ટ્રાન્સફર શરૂ કરવા માટે કૃપા કરીને વાઇ-ફાઇ ચાલુ કરો.",
        recoverySuggestion = "Open Android Quick Settings or tap 'Enable Wi-Fi' to turn on your wireless adapter."
    ),
    BLUETOOTH_DISABLED(
        englishMessage = "Bluetooth is turned off. Enable Bluetooth to use RFCOMM small-file fallback.",
        gujaratiMessage = "બ્લૂટૂથ બંધ છે. નાની ફાઇલ ટ્રાન્સફર કરવા માટે બ્લૂટૂથ ચાલુ કરો.",
        recoverySuggestion = "Enable Bluetooth in system settings before scanning for Bluetooth peers."
    ),
    PERMISSION_DENIED(
        englishMessage = "Required nearby device permissions were denied.",
        gujaratiMessage = "નજીકના ઉપકરણો શોધવા માટે જરૂરી પરવાનગી નકારવામાં આવી છે.",
        recoverySuggestion = "Grant the requested permission so Zender can discover nearby Android devices offline."
    ),
    LOCATION_MODE_DISABLED(
        englishMessage = "System Location service is turned off, which Android requires for Wi-Fi Direct / Hotspot discovery on this OS version.",
        gujaratiMessage = "લોકેશન સર્વિસ બંધ છે. આ એન્ડ્રોઇડ વર્ઝન પર વાઇ-ફાઇ ડાયરેક્ટ માટે લોકેશન ચાલુ હોવું જરૂરી છે.",
        recoverySuggestion = "Turn on Location in Android settings and retry discovery."
    ),
    DEVICE_UNAVAILABLE(
        englishMessage = "Target peer device is no longer reachable within offline range.",
        gujaratiMessage = "પસંદ કરેલ ઉપકરણ હવે ઓફલાઇન રેન્જમાં ઉપલબ્ધ નથી.",
        recoverySuggestion = "Keep both phones within 5 meters and re-scan or use QR pairing."
    ),
    CONNECTION_TIMEOUT(
        englishMessage = "Connection timed out while waiting for the peer handshake.",
        gujaratiMessage = "અન્ય ઉપકરણ સાથે જોડાણનો સમય સમાપ્ત થઈ ગયો છે.",
        recoverySuggestion = "Verify both phones have Zender open and are on the same offline transport mode."
    ),
    UNSUPPORTED_CONNECTION_METHOD(
        englishMessage = "This Android device hardware or OS does not support the selected offline method.",
        gujaratiMessage = "આ એન્ડ્રોઇડ ફોન પસંદ કરેલ ઓફલાઇન કનેક્શન પદ્ધતિને સપોર્ટ કરતો નથી.",
        recoverySuggestion = "Switch to Same Wi-Fi Network (NSD) or Manual IP/QR Fallback."
    ),
    INSUFFICIENT_STORAGE(
        englishMessage = "Not enough free storage space to receive the incoming files.",
        gujaratiMessage = "આવતી ફાઇલો સેવ કરવા માટે ફોનમાં પૂરતી ખાલી જગ્યા નથી.",
        recoverySuggestion = "Free up internal storage or choose a different download directory in Settings."
    ),
    FILE_READ_FAILURE(
        englishMessage = "Unable to read the selected source file through Storage Access Framework.",
        gujaratiMessage = "પસંદ કરેલ ફાઇલ વાંચવામાં ભૂલ આવી છે.",
        recoverySuggestion = "Re-select the file using the system file picker and ensure it was not moved or deleted."
    ),
    INTERRUPTED_TRANSFER(
        englishMessage = "Transfer socket was interrupted before completion.",
        gujaratiMessage = "ટ્રાન્સફર પૂર્ણ થાય તે પહેલાં કનેક્શન તૂટી ગયું.",
        recoverySuggestion = "Tap 'Retry / Resume' to continue from the last verified chunk offset."
    ),
    HASH_MISMATCH(
        englishMessage = "SHA-256 integrity verification failed! The received file was discarded for your security.",
        gujaratiMessage = "SHA-256 સુરક્ષા ચકાસણી નિષ્ફળ! સુરક્ષા માટે અપૂર્ણ ફાઇલ દૂર કરવામાં આવી છે.",
        recoverySuggestion = "Retry the file transfer over a stable Wi-Fi Direct or Local Wi-Fi connection."
    ),
    DUPLICATE_FILE_CONFLICT(
        englishMessage = "A file with the same name already exists; safely renamed to preserve existing data.",
        gujaratiMessage = "આ નામની ફાઇલ પહેલેથી અસ્તિત્વમાં છે; સુરક્ષિત રીતે નવું નામ આપવામાં આવ્યું છે.",
        recoverySuggestion = "Both files have been preserved in your Zender download directory."
    ),
    USER_CANCELLED(
        englishMessage = "Transfer was cancelled by user action.",
        gujaratiMessage = "વપરાશકર્તા દ્વારા ટ્રાન્સફર રદ કરવામાં આવ્યું છે.",
        recoverySuggestion = "You can restart the transfer anytime from Transfer Queue or History."
    ),
    QR_INVALID_OR_EXPIRED(
        englishMessage = "QR pairing code is invalid, expired, or has already been used (replay blocked).",
        gujaratiMessage = "QR કોડ અમાન્ય છે, સમયમર્યાદા સમાપ્ત થઈ ગઈ છે અથવા પહેલેથી વપરાયેલ છે.",
        recoverySuggestion = "Ask the receiving phone to refresh its QR pairing screen and scan again."
    ),
    FILE_SIZE_LIMIT_EXCEEDED(
        englishMessage = "File size exceeds your configured maximum transfer size limit.",
        gujaratiMessage = "ફાઇલનું કદ તમારી નિર્ધારિત મર્યાદા કરતાં વધુ છે.",
        recoverySuggestion = "Increase the maximum file size limit in Zender Settings if you trust this transfer."
    );

    fun formattedMessage(includeGujarati: Boolean = true): String {
        return if (includeGujarati) {
            "$englishMessage\n($gujaratiMessage)"
        } else {
            englishMessage
        }
    }
}
