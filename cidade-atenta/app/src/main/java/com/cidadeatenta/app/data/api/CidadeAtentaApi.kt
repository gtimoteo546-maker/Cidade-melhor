package com.cidadeatenta.app.data.api

import com.cidadeatenta.app.data.model.Category
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.model.StatusHistoryItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Multipart
import retrofit2.http.Part
import okhttp3.RequestBody
import okhttp3.MultipartBody

interface CidadeAtentaApi {
    @GET("api/v1/categories")
    suspend fun getCategories(): List<Category>

    @Multipart
    @POST("api/v1/reports")
    suspend fun createReport(
        @Part("category_id") categoryId: RequestBody,
        @Part("description") description: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("address") address: RequestBody?,
        @Part("anonymous") anonymous: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Report

    @GET("api/v1/reports/my")
    suspend fun getMyReports(): List<Report>

    @GET("api/v1/reports/{id}")
    suspend fun getReportDetails(@Path("id") id: String): Report

    @GET("api/v1/reports/public-map")
    suspend fun getPublicMapReports(): List<com.cidadeatenta.app.data.model.PublicMapReport>

    @GET("api/v1/reports/{id}/history")
    suspend fun getReportHistory(@Path("id") id: String): List<StatusHistoryItem>

    @retrofit2.http.PATCH("api/v1/admin/reports/{report_id}/status")
    suspend fun updateStatus(
        @Path("report_id") reportId: String,
        @Body body: com.cidadeatenta.app.schemas.UpdateStatusRequest
    ): Report

    @GET("api/v1/admin/metrics/overview")
    suspend fun getMetrics(): com.cidadeatenta.app.data.model.AdminMetrics

    @Multipart
    @POST("api/v1/admin/reports/{report_id}/resolution-images")
    suspend fun addResolutionImage(
        @Path("report_id") reportId: String,
        @Part file: MultipartBody.Part
    ): Report
}
