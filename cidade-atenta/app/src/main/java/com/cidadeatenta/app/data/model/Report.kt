package com.cidadeatenta.app.data.model

data class Report(
    val id: String,
    val protocol: String,
    val category_id: String,
    val category_name: String,
    val description: String,
    val status: String, // "submitted" | "received" | "in_analysis" | "in_progress" | "resolved"
    val latitude: Double,
    val longitude: Double,
    val address: String?,
    val anonymous: Boolean,
    val author_name: String?,
    val created_at: String,
    val updated_at: String,
    val image_urls: List<String>,
    val resolution_image_urls: List<String>,
    val status_history: List<StatusHistoryItem>
)

object ReportStatus {
    const val SUBMITTED = "submitted"
    const val RECEIVED = "received"
    const val IN_ANALYSIS = "in_analysis"
    const val IN_PROGRESS = "in_progress"
    const val RESOLVED = "resolved"
}
