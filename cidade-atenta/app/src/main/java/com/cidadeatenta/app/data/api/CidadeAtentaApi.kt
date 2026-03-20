package com.cidadeatenta.app.data.api

import com.cidadeatenta.app.data.model.Category
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.model.StatusHistoryItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CidadeAtentaApi {
    @GET("api/v1/categories")
    suspend fun getCategories(): List<Category>

    @POST("api/v1/reports")
    suspend fun createReport(@Body reportPayload: Map<String, Any>): Report

    @GET("api/v1/reports/my")
    suspend fun getMyReports(): List<Report>

    @GET("api/v1/reports/{id}")
    suspend fun getReportDetails(@Path("id") id: String): Report

    @GET("api/v1/reports/public-map")
    suspend fun getPublicMapReports(): List<Report>

    @GET("api/v1/reports/{id}/history")
    suspend fun getReportHistory(@Path("id") id: String): List<StatusHistoryItem>
}
