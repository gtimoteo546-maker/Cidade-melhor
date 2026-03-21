package com.cidadeatenta.app.data.model

data class PublicMapReport(
    val id: String,
    val category_name: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val description: String,
    val author_name: String?,
    val image_urls: List<String>,
    val created_at: String
)
