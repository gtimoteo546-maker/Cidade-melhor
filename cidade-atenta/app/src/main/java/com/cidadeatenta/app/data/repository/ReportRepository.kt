package com.cidadeatenta.app.data.repository

import com.cidadeatenta.app.data.api.CidadeAtentaApi
import com.cidadeatenta.app.data.model.Category
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.model.StatusHistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ReportRepository(private val api: CidadeAtentaApi) {

    fun getCategories(): Flow<Result<List<Category>>> = flow {
        emit(Result.success(api.getCategories()))
    }

    fun getMyReports(): Flow<Result<List<Report>>> = flow {
        try {
            emit(Result.success(api.getMyReports()))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun getPublicMapReports(): Flow<Result<List<Report>>> = flow {
        try {
            emit(Result.success(api.getPublicMapReports()))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun getReportDetails(id: String): Flow<Result<Report>> = flow {
        try {
            emit(Result.success(api.getReportDetails(id)))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun getReportHistory(id: String): Flow<Result<List<StatusHistoryItem>>> = flow {
        try {
            emit(Result.success(api.getReportHistory(id)))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun createReport(
        categoryId: String,
        description: String,
        latitude: Double,
        longitude: Double,
        address: String?,
        anonymous: Boolean,
        imageUrls: List<String>
    ): Flow<Result<Report>> = flow {
        try {
            val payload = mapOf<String, Any>(
                "category_id" to categoryId,
                "description" to description,
                "latitude" to latitude,
                "longitude" to longitude,
                "address" to (address ?: ""),
                "anonymous" to anonymous,
                "image_urls" to imageUrls
            )
            val newReport = api.createReport(payload)
            emit(Result.success(newReport))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
