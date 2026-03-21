package com.cidadeatenta.app.data.repository

import com.cidadeatenta.app.data.api.CidadeAtentaApi
import com.cidadeatenta.app.data.model.Category
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.model.StatusHistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaType
import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody.Companion.asRequestBody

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

    fun getPublicMapReports(): Flow<Result<List<com.cidadeatenta.app.data.model.PublicMapReport>>> = flow {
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
        imageUris: List<Uri>,
        context: Context
    ): Flow<Result<Report>> = flow {
        try {
            val catIdBody = categoryId.toRequestBody("text/plain".toMediaTypeOrNull())
            val descBody = description.toRequestBody("text/plain".toMediaTypeOrNull())
            val latBody = latitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val lngBody = longitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val addrBody = address?.toRequestBody("text/plain".toMediaTypeOrNull())
            val anonBody = anonymous.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            val imageParts = imageUris.mapNotNull { uri ->
                val bytes = context.contentResolver.openInputStream(uri)?.readBytes()
                if (bytes != null) {
                    val reqFile = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("images", "upload.jpg", reqFile)
                } else null
            }

            val newReport = api.createReport(
                catIdBody, descBody, latBody, lngBody, addrBody, anonBody, imageParts
            )
            emit(Result.success(newReport))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun updateReportStatus(reportId: String, newStatus: String, note: String): Flow<Result<Report>> = flow {
        try {
            val body = com.cidadeatenta.app.schemas.UpdateStatusRequest(newStatus, note)
            emit(Result.success(api.updateStatus(reportId, body)))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun getMetrics(): Flow<Result<com.cidadeatenta.app.data.model.AdminMetrics>> = flow {
        try {
            emit(Result.success(api.getMetrics()))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun addResolutionImage(reportId: String, imageUri: android.net.Uri, context: android.content.Context): Flow<Result<Report>> = flow {
        try {
            val file = com.cidadeatenta.app.utils.UriUtils.getFileFromUri(context, imageUri)
            val requestFile = okhttp3.RequestBody.create("image/*".toMediaType(), file)
            val body = okhttp3.MultipartBody.Part.createFormData("file", file.name, requestFile)
            emit(Result.success(api.addResolutionImage(reportId, body)))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
