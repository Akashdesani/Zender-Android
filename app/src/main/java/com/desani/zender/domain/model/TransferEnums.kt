package com.desani.zender.domain.model

enum class TransferDirection {
    OUTGOING,
    INCOMING
}

enum class TransferStatus(val englishLabel: String, val gujaratiLabel: String) {
    QUEUED("Queued", "કતારમાં"),
    CONNECTING("Connecting", "જોડાઈ રહ્યું છે"),
    HANDSHAKING("Authenticating TLS", "સુરક્ષા ચકાસણી"),
    IN_PROGRESS("Transferring", "ટ્રાન્સફર ચાલુ છે"),
    PAUSED("Paused", "અટકાવેલ"),
    VERIFYING_HASH("Verifying SHA-256", "SHA-256 ચકાસણી"),
    COMPLETED("Completed", "પૂર્ણ થયું"),
    FAILED("Failed", "નિષ્ફળ"),
    CANCELLED("Cancelled", "રદ કરેલ");

    val isTerminal: Boolean
        get() = this == COMPLETED || this == FAILED || this == CANCELLED
}

enum class FileCategory(val title: String, val gujaratiTitle: String) {
    PHOTOS("Photos", "ફોટા"),
    VIDEOS("Videos", "વિડિયો"),
    MUSIC("Music", "સંગીત"),
    DOCUMENTS("Documents", "દસ્તાવેજો"),
    APPS_APK("APKs", "એપ્લિકેશન (APK)"),
    ARCHIVES("Folders & Archives", "ફોલ્ડર અને આર્કાઇવ"),
    OTHER("Other Files", "અન્ય ફાઇલો")
}
