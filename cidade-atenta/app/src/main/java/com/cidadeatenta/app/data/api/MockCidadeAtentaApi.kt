package com.cidadeatenta.app.data.api

import com.cidadeatenta.app.data.model.Category
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.model.ReportStatus
import com.cidadeatenta.app.data.model.StatusHistoryItem
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MockCidadeAtentaApi : CidadeAtentaApi {

    private val categories = listOf(
        Category("1", "Buraco na rua", "ic_hole"),
        Category("2", "Iluminação com defeito", "ic_lightbulb"),
        Category("3", "Lixo acumulado", "ic_trash"),
        Category("4", "Vazamentos de água", "ic_water"),
        Category("5", "Esgoto", "ic_sewer"),
        Category("6", "Bueiros entupidos", "ic_drain"),
        Category("7", "Mato alto", "ic_grass"),
        Category("8", "Calçadas danificadas", "ic_sidewalk"),
        Category("9", "Sinalização quebrada", "ic_sign")
    )

    private val myReports = mutableListOf<Report>()
    private val publicReports = mutableListOf<Report>()
    
    // Armazenamento temporário para a última imagem capturada no Mock
    companion object {
        var lastMockImageUri: String? = null
    }

    init {
        // Populating some initial data
        val report1 = Report(
            id = UUID.randomUUID().toString(),
            protocol = "O-2023-0001",
            category_id = "1",
            category_name = "Buraco na rua",
            description = "Enorme buraco na via principal causando acidentes.",
            status = ReportStatus.IN_PROGRESS,
            latitude = -23.550520,
            longitude = -46.633308,
            address = "Rua Principal, Centro",
            anonymous = false,
            author_name = "Guilherme",
            created_at = getCurrentDate(),
            updated_at = getCurrentDate(),
            image_urls = listOf("https://dummyimage.com/600x400/000/fff&text=Buraco"),
            resolution_image_urls = emptyList(),
            status_history = listOf(
                StatusHistoryItem(ReportStatus.SUBMITTED, "Enviado", getCurrentDate(), null),
                StatusHistoryItem(ReportStatus.RECEIVED, "Recebido", getCurrentDate(), null),
                StatusHistoryItem(ReportStatus.IN_PROGRESS, "Em andamento", getCurrentDate(), "Equipe a caminho.")
            )
        )

        myReports.add(report1)
        publicReports.add(report1)
    }

    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).format(Date())
    }

    override suspend fun getCategories(): List<Category> {
        delay(500) // simulated network delay
        return categories
    }

    private fun okhttp3.RequestBody?.readString(): String {
        if (this == null) return ""
        val buffer = okio.Buffer()
        this.writeTo(buffer)
        return buffer.readUtf8()
    }

    override suspend fun createReport(
        categoryId: okhttp3.RequestBody,
        description: okhttp3.RequestBody,
        latitude: okhttp3.RequestBody,
        longitude: okhttp3.RequestBody,
        address: okhttp3.RequestBody?,
        anonymous: okhttp3.RequestBody,
        images: List<okhttp3.MultipartBody.Part>
    ): Report {
        delay(1000)
        
        val catId = categoryId.readString()
        val desc = description.readString()
        val lat = latitude.readString().toDoubleOrNull() ?: 0.0
        val lng = longitude.readString().toDoubleOrNull() ?: 0.0
        val addr = address?.readString() ?: "Localização capturada"
        val isAnon = anonymous.readString().toBoolean()
        
        val category = categories.find { it.id == catId }
        
        val newReport = Report(
            id = java.util.UUID.randomUUID().toString(),
            protocol = "O-2023-${(1000..9999).random()}",
            category_id = catId,
            category_name = category?.name ?: "Geral",
            description = desc,
            status = ReportStatus.SUBMITTED,
            latitude = lat,
            longitude = lng,
            address = addr,
            anonymous = isAnon,
            author_name = if (isAnon) null else "Usuário Teste",
            created_at = getCurrentDate(),
            updated_at = getCurrentDate(),
            image_urls = if (lastMockImageUri != null) listOf(lastMockImageUri!!) else if (images.isNotEmpty()) listOf("https://images.unsplash.com/photo-1584467735815-f778f274e296?auto=format&fit=crop&w=800&q=80") else emptyList(),
            resolution_image_urls = emptyList(),
            status_history = listOf(
                StatusHistoryItem(ReportStatus.SUBMITTED, "Enviado", getCurrentDate(), "Sua ocorrência foi registrada.")
            )
        )
        myReports.add(0, newReport)
        publicReports.add(0, newReport)
        return newReport
    }

    override suspend fun getMyReports(): List<Report> {
        delay(800)
        return myReports
    }

    override suspend fun getReportDetails(id: String): Report {
        delay(500)
        return publicReports.find { it.id == id } ?: throw Exception("Report not found")
    }

    override suspend fun getPublicMapReports(): List<com.cidadeatenta.app.data.model.PublicMapReport> {
        delay(800)
        return publicReports.map { r ->
            com.cidadeatenta.app.data.model.PublicMapReport(
                id = r.id,
                category_name = r.category_name,
                status = r.status,
                latitude = r.latitude,
                longitude = r.longitude,
                description = r.description,
                author_name = r.author_name,
                image_urls = r.image_urls,
                created_at = r.created_at
            )
        }
    }


    override suspend fun getReportHistory(id: String): List<StatusHistoryItem> {
        delay(500)
        return publicReports.find { it.id == id }?.status_history ?: emptyList()
    }

    override suspend fun updateStatus(
        reportId: String,
        body: com.cidadeatenta.app.schemas.UpdateStatusRequest
    ): Report {
        delay(800)
        val report = publicReports.find { it.id == reportId } ?: throw Exception("Report not found")
        val updatedReport = report.copy(
            status = body.status,
            updated_at = getCurrentDate()
        )
        // Update in lists
        publicReports.remove(report)
        publicReports.add(updatedReport)
        
        // Find in myReports and update too if exists
        myReports.find { it.id == reportId }?.let {
            myReports.remove(it)
            myReports.add(updatedReport)
        }
        
        return updatedReport
    }

    override suspend fun getMetrics(): com.cidadeatenta.app.data.model.AdminMetrics {
        delay(500)
        val total = publicReports.size
        val valByStatus = publicReports.groupBy { it.status }.mapValues { it.value.size }
        val valByCat = publicReports.groupBy { it.category_name ?: "Geral" }.mapValues { it.value.size }
        
        return com.cidadeatenta.app.data.model.AdminMetrics(
            total = total,
            by_status = valByStatus,
            by_category = valByCat,
            total_resolved = valByStatus.getOrDefault("resolved", 0),
            total_pending = total - valByStatus.getOrDefault("resolved", 0)
        )
    }

    override suspend fun addResolutionImage(
        reportId: String,
        file: okhttp3.MultipartBody.Part
    ): Report {
        delay(1000)
        val report = publicReports.find { it.id == reportId } ?: throw Exception("Report not found")
        // No mock, a gente só finge que deu certo adicionando uma URL fake
        val updatedReport = report.copy(
            resolution_image_urls = report.resolution_image_urls + "https://images.unsplash.com/photo-1581092160607-ee22621dd758?auto=format&fit=crop&w=800&q=80",
            status = "resolved",
            updated_at = getCurrentDate()
        )
        publicReports.remove(report)
        publicReports.add(updatedReport)
        return updatedReport
    }
}
