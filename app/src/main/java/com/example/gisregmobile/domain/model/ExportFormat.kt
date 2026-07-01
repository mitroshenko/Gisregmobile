package com.example.gisregmobile.domain.model

/**
 * Формат экспорта данных
 */
enum class ExportFormat(val displayName: String, val extension: String, val mimeType: String) {
    PDF("PDF документ", "pdf", "application/pdf"),
    DOCX("Word документ", "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    XLSX("Excel таблица", "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    CSV("CSV таблица", "csv", "text/csv"),
    JSON("JSON файл", "json", "application/json");

    companion object {
        fun fromExtension(ext: String): ExportFormat? {
            return values().find { it.extension.equals(ext, ignoreCase = true) }
        }
    }
}