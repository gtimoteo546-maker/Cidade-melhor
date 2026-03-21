package com.cidadeatenta.app.schemas

data class UpdateStatusRequest(
    val status: String,
    val note: String
)
