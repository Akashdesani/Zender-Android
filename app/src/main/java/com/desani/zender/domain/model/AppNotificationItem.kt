package com.desani.zender.domain.model

data class AppNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val gujaratiSubtitle: String,
    val timestampMillis: Long,
    val isError: Boolean = false,
    val isRead: Boolean = false
)
