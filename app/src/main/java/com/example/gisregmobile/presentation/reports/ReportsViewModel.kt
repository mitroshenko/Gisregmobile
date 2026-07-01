package com.example.gisregmobile.presentation.reports

import android.content.Context
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.SectionEntity
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.database.entity.SectionEntity
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.repository.BurialRepository
import com.example.gisregmobile.data.repository.SectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import javax.inject.Inject

/**
 * ViewModel для экрана отчётов
 */
@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val sectionRepository: SectionRepository,
    private val burialRepository: BurialRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // Тип отчёта
    private val _reportType = MutableStateFlow(ReportType.SECTION)
    val reportType = _reportType.asStateFlow()

    // Выбранная секция
    private val _selectedSection = MutableStateFlow<SectionEntity?>(null)
    val selectedSection = _selectedSection.asStateFlow()

    // Список секций для dropdown
    val sections = sectionRepository.getAllSections()

    // Период
    private val _dateFrom = MutableStateFlow<Long?>(null)
    val dateFrom = _dateFrom.asStateFlow()

    private val _dateTo = MutableStateFlow<Long?>(null)
    val dateTo = _dateTo.asStateFlow()

    // Опции
    private val _includePhotos = MutableStateFlow(false)
    val includePhotos = _includePhotos.asStateFlow()

    private val _includeStructures = MutableStateFlow(true)
    val includeStructures = _includeStructures.asStateFlow()

    private val _onlyMilitary = MutableStateFlow(false)
    val onlyMilitary = _onlyMilitary.asStateFlow()

    // Результат генерации отчёта
    private val _reportResult = MutableStateFlow<ReportResult?>(null)
    val reportResult = _reportResult.asStateFlow()

    // Состояние загрузки
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // === Методы ===

    fun setReportType(type: ReportType) { _reportType.value = type }
    fun setSelectedSection(section: SectionEntity) { _selectedSection.value = section }
    fun setDateFrom(timestamp: Long?) { _dateFrom.value = timestamp }
    fun setDateTo(timestamp: Long?) { _dateTo.value = timestamp }
    fun toggleIncludePhotos() { _includePhotos.value = !_includePhotos.value }
    fun toggleIncludeStructures() { _includeStructures.value = !_includeStructures.value }
    fun toggleOnlyMilitary() { _onlyMilitary.value = !_onlyMilitary.value }

    /**
     * Генерация отчёта
     */
    fun generateReport(format: ReportFormat) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val data = collectReportData()
                val filePath = when (format) {
                    ReportFormat.DOCX -> generateDocx(data)
                    ReportFormat.PDF -> generatePdf(data)
                }
                _reportResult.value = ReportResult.Success(filePath)
            } catch (e: Exception) {
                _reportResult.value = ReportResult.Error(e.message ?: "Ошибка генерации отчёта")
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Сбор данных для отчёта
     */
    private suspend fun collectReportData(): ReportData {
        val section = _selectedSection.value
        val burials = when (_reportType.value) {
            ReportType.SECTION -> {
                if (section != null) {
                    burialRepository.getBurialsBySectionSync(section.id)
                } else {
                    emptyList()
                }
            }
            ReportType.CEMETERY -> {
                burialRepository.getAllBurialsSync()
            }
        }

        // Фильтрация по периоду
        val filteredByDate = burials.filter { burial ->
            val fromOk = _dateFrom.value == null || burial.timestamp >= _dateFrom.value!!
            val toOk = _dateTo.value == null || burial.timestamp <= _dateTo.value!!
            fromOk && toOk
        }

        // Фильтрация по типу
        val filteredByType = if (_onlyMilitary.value) {
            filteredByDate.filter { it.burialType == "military" }
        } else {
            filteredByDate
        }

        // Загрузка сооружений
        val structuresMap = mutableMapOf<Long, List<StructureEntity>>()
        if (_includeStructures.value) {
            filteredByType.forEach { burial ->
                structuresMap[burial.id] =
                    burialRepository.getStructuresByBurialSync(burial.id)
            }
        }

        return ReportData(
            sections = if (_reportType.value == ReportType.CEMETERY) {
                sectionRepository.getAllSectionsSync()
            } else {
                listOfNotNull(section)
            },
            burials = filteredByType,
            structuresMap = structuresMap,
            includePhotos = _includePhotos.value,
            includeStructures = _includeStructures.value
        )
    }

    /**
     * Генерация DOCX отчёта
     */
    private fun generateDocx(data: ReportData): String {
        // Используем Apache POI для генерации DOCX
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val fileName = "Report_${System.currentTimeMillis()}.docx"
        val file = File(docsDir, fileName)

        // Создание документа
        val document = org.apache.poi.xwpf.usermodel.XWPFDocument()

        // Заголовок
        val title = document.createParagraph()
        title.alignment = org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER
        val titleRun = title.createRun()
        titleRun.setText("Отчёт по захоронениям")
        titleRun.setBold(true)
        titleRun.setFontSize(18)

        // Дата генерации
        val datePara = document.createParagraph()
        datePara.alignment = org.apache.poi.xwpf.usermodel.ParagraphAlignment.RIGHT
        val dateRun = datePara.createRun()
        dateRun.setText("Дата: ${SimpleDateFormat("dd.MM.yyyy HH:mm").format(Date())}")
        dateRun.setFontSize(10)

        // Общая статистика
        val statsPara = document.createParagraph()
        val statsRun = statsPara.createRun()
        statsRun.setText("Всего захоронений: ${data.burials.size}")
        statsRun.setFontSize(12)

        // Данные по секциям
        data.sections.forEach { section ->
            val sectionPara = document.createParagraph()
            val sectionRun = sectionPara.createRun()
            sectionRun.setText("Секция: ${section.name}")
            sectionRun.setBold(true)
            sectionRun.setFontSize(14)

            val sectionBurials = data.burials.filter { it.sectionId == section.id }
            sectionBurials.forEach { burial ->
                val burialPara = document.createParagraph()
                val burialRun = burialPara.createRun()
                burialRun.setText(
                    "  Ряд ${burial.rowNumber}, Место ${burial.placeNumber} — " +
                            "Тип: ${burial.burialType}, Ухож: ${burial.isCared}, Ограда: ${burial.hasFence}"
                )
                burialRun.setFontSize(11)

                // Сооружения
                val structures = data.structuresMap[burial.id] ?: emptyList()
                structures.forEach { structure ->
                    val structPara = document.createParagraph()
                    val structRun = structPara.createRun()
                    structRun.setText(
                        "    ${structure.surname ?: ""} ${structure.firstName ?: ""} " +
                                "${structure.patronymic ?: ""} — " +
                                "Рождение: ${structure.birthDate ?: "н/д"}, " +
                                "Смерть: ${structure.deathDate ?: "н/д"}"
                    )
                    structRun.setFontSize(10)
                }
            }
        }

        // Сохранение файла
        FileOutputStream(file).use { out ->
            document.write(out)
        }
        document.close()

        return file.absolutePath
    }

    /**
     * Генерация PDF отчёта
     */
    private fun generatePdf(data: ReportData): String {
        // Используем iTextPDF для генерации PDF
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val fileName = "Report_${System.currentTimeMillis()}.pdf"
        val file = File(docsDir, fileName)

        // Создание PDF документа
        val pdfWriter = com.itextpdf.kernel.pdf.PdfWriter(file)
        val pdfDocument = com.itextpdf.kernel.pdf.PdfDocument(pdfWriter)
        val document = com.itextpdf.layout.Document(pdfDocument)

        // Заголовок
        document.add(
            com.itextpdf.layout.element.Paragraph("Отчёт по захоронениям")
                .setFontSize(18f)
                .setBold()
                .setTextAlignment(com.itextpdf.layout.property.TextAlignment.CENTER)
        )

        // Дата
        document.add(
            com.itextpdf.layout.element.Paragraph(
                "Дата: ${SimpleDateFormat("dd.MM.yyyy HH:mm").format(Date())}"
            ).setFontSize(10f)
                .setTextAlignment(com.itextpdf.layout.property.TextAlignment.RIGHT)
        )

        // Статистика
        document.add(
            com.itextpdf.layout.element.Paragraph("Всего захоронений: ${data.burials.size}")
                .setFontSize(12f)
        )

        // Таблица захоронений
        val table = com.itextpdf.layout.element.Table(floatArrayOf(1f, 1f, 1f, 1f, 1f))
        table.addHeaderCell("Ряд")
        table.addHeaderCell("Место")
        table.addHeaderCell("Тип")
        table.addHeaderCell("Ухож.")
        table.addHeaderCell("Ограда")

        data.burials.forEach { burial ->
            table.addCell(burial.rowNumber.toString())
            table.addCell(burial.placeNumber.toString())
            table.addCell(burial.burialType)
            table.addCell(if (burial.isCared) "Да" else "Нет")
            table.addCell(if (burial.hasFence) "Да" else "Нет")
        }

        document.add(table)
        document.close()

        return file.absolutePath
    }

    /**
     * Сброс результата
     */
    fun resetReportResult() {
        _reportResult.value = null
    }

    // === Вспомогательные классы ===

    enum class ReportType { SECTION, CEMETERY }
    enum class ReportFormat { DOCX, PDF }

    data class ReportData(
        val sections: List<SectionEntity>,
        val burials: List<BurialEntity>,
        val structuresMap: Map<Long, List<StructureEntity>>,
        val includePhotos: Boolean,
        val includeStructures: Boolean
    )

    sealed class ReportResult {
        data class Success(val filePath: String) : ReportResult()
        data class Error(val message: String) : ReportResult()
    }
}