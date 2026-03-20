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

    override suspend fun createReport(reportPayload: Map<String, Any>): Report {
        delay(1000)
        
        val categoryId = reportPayload["category_id"] as? String ?: "1"
        val category = categories.find { it.id == categoryId }
        
        val newReport = Report(
            id = UUID.randomUUID().toString(),
            protocol = "O-2023-${(1000..9999).random()}",
            category_id = categoryId,
            category_name = category?.name ?: "Outro",
            description = reportPayload["description"] as? String ?: "",
            status = ReportStatus.SUBMITTED,
            latitude = reportPayload["latitude"] as? Double ?: 0.0,
            longitude = reportPayload["longitude"] as? Double ?: 0.0,
            address = reportPayload["address"] as? String,
            anonymous = reportPayload["anonymous"] as? Boolean ?: false,
            created_at = getCurrentDate(),
            updated_at = getCurrentDate(),
            image_urls = reportPayload["image_urls"] as? List<String> ?: emptyList(),
            resolution_image_urls = emptyList(),
            status_history = listOf(
                StatusHistoryItem(ReportStatus.SUBMITTED, "Enviado", getCurrentDate(), "Sua ocorrência foi registrada.")
            )
        )
        myReports.add(0, newReport) // add at the top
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

    override suspend fun getPublicMapReports(): List<Report> {
        delay(800)
        return publicReports
    }

    override suspend fun getReportHistory(id: String): List<StatusHistoryItem> {
        delay(500)
        return publicReports.find { it.id == id }?.status_history ?: emptyList()
    }
}
