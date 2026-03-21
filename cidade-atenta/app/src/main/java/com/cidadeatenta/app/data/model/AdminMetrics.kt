package com.cidadeatenta.app.data.model

data class AdminMetrics(
    val total: Int,
    val by_status: Map<String, Int>,
    val by_category: Map<String, Int>,
    val total_resolved: Int,
    val total_pending: Int
)
