package com.cidadeatenta.app.utils

import androidx.compose.ui.graphics.Color
import com.cidadeatenta.app.data.model.ReportStatus

object StatusUtils {
    fun getLabel(status: String): String {
        return when (status) {
            ReportStatus.SUBMITTED -> "Enviado"
            ReportStatus.RECEIVED -> "Recebido"
            ReportStatus.IN_ANALYSIS -> "Em Análise"
            ReportStatus.IN_PROGRESS -> "Em Andamento"
            ReportStatus.RESOLVED -> "Resolvido"
            else -> status.replaceFirstChar { it.uppercase() }
        }
    }

    fun getColor(status: String): Color {
        return when (status) {
            ReportStatus.SUBMITTED -> Color(0xFF673AB7) // Deep Purple
            ReportStatus.RECEIVED -> Color(0xFF009688) // Teal
            ReportStatus.IN_ANALYSIS -> Color(0xFFFFC107) // Amber
            ReportStatus.IN_PROGRESS -> Color(0xFF2196F3) // Blue
            ReportStatus.RESOLVED -> Color(0xFF4CAF50) // Green
            else -> Color.Gray
        }
    }
}
