package com.cidadeatenta.app.data.model

data class StatusHistoryItem(
    val status: String,
    val label: String,
    val changed_at: String,
    val note: String?
)
