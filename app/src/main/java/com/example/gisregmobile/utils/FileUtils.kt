package com.example.gisregmobile.utils

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.StatFs
import android.util.Log
import androidx.core.content.FileProvider
import com.example.gisregmobile.data.local.SectionEntity
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.StructureEntity
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Утилиты для работы с файлами
 */
@Singleton
class FileUtils @Inject constructor() {

    companion object {
        private const val TAG = "FileUtils"
    }

    /**
     * Создание директории для фото
     */
    fun createPhotosDirectory(context: Context): File {
        val photosDir = File(context.filesDir, "photos")
        if (!photosDir.exists()) {
            photosDir.mkdirs()
        }
        return photosDir
    }

    /**
     * Создание директории для отчётов
     */
    fun createReportsDirectory(context: Context): File {
        val reportsDir = File(context.getExternalFilesDir(null), "reports")
        if (!reportsDir.exists()) {
            reportsDir.mkdirs()
        }
        return reportsDir
    }

    /**
     * Генерация DOCX отчёта по секции
     */
    fun generateSectionDocxReport(
        context: Context,
        section: SectionEntity,
        burials: List<BurialEntity>,
        structures: List<StructureEntity>
    ): File? {
        return try {
            val reportsDir = createReportsDirectory(context)
            val fileName = "Отчёт_${section.name}_${System.currentTimeMillis()}.docx"
            val file = File(reportsDir, fileName)

            val document = XWPFDocument()

            // Заголовок
            val title = document.createParagraph()
            title.alignment = org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER
            val titleRun = title.createRun()
            titleRun.setText("Отчёт по секции ${section.name}")
            titleRun.setBold(true)
            titleRun.setFontSize(16)

            // Общая информация
            document.createParagraph().createRun().setText("")
            val infoPara = document.createParagraph()
            infoPara.createRun().setText("Общее количество захоронений: ${burials.size}")
            infoPara.createRun().addBreak()
            infoPara.createRun().setText("Дата формирования: ${
                SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(
                    Date()
                )}")

            // Список захоронений
            document.createParagraph().createRun().setText("")
            val headerPara = document.createParagraph()
            headerPara.createRun().setText("Список захоронений:")
            headerPara.createRun().setBold(true)

            burials.forEach { burial ->
                val burialPara = document.createParagraph()

                val typeText = when (burial.burialType) {
                    "ordinary" -> "Обычное"
                    "military" -> "Воинское"
                    "famous" -> "Известного человека"
                    "family" -> "Семейное"
                    else -> burial.burialType
                }

                burialPara.createRun().setText("• Ряд ${burial.rowNumber}, Место ${burial.placeNumber}")
                burialPara.createRun().addBreak()
                burialPara.createRun().setText("  Тип: $typeText")
                burialPara.createRun().addBreak()
                burialPara.createRun().setText("  Ухоженное: ${if (burial.isCared) "Да" else "Нет"}, Ограда: ${if (burial.hasFence) "Да" else "Нет"}")

                if (!burial.size.isNullOrBlank()) {
                    burialPara.createRun().addBreak()
                    burialPara.createRun().setText("  Размер: ${burial.size} м")
                }

                // Сооружения для данного захоронения
                val burialStructures = structures.filter { it.burialId == burial.id }
                if (burialStructures.isNotEmpty()) {
                    burialPara.createRun().addBreak()
                    burialPara.createRun().setText("  Сооружения:")

                    burialStructures.forEach { structure ->
                        val structurePara = document.createParagraph()
                        structurePara.createRun().setText("    - ${structure.surname ?: ""} ${structure.firstName ?: ""} ${structure.patronymic ?: ""}".trim())

                        if (!structure.birthDate.isNullOrBlank() || !structure.deathDate.isNullOrBlank()) {
                            structurePara.createRun().addBreak()
                            val dates = mutableListOf<String>()
                            if (!structure.birthDate.isNullOrBlank()) dates.add("род. ${structure.birthDate}")
                            if (!structure.deathDate.isNullOrBlank()) dates.add("умер ${structure.deathDate}")
                            structurePara.createRun().setText("      ${dates.joinToString(", ")}")
                        }
                    }
                }

                burialPara.createRun().addBreak()
            }

            // Сохранение файла
            FileOutputStream(file).use { output ->
                document.write(output)
            }
            document.close()

            file
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка генерации DOCX: ${e.message}")
            null
        }
    }

    /**
     * Генерация PDF отчёта
     */
    fun generateSectionPdfReport(
        context: Context,
        section: SectionEntity,
        burials: List<BurialEntity>,
        structures: List<StructureEntity>
    ): File? {
        return try {
            val reportsDir = createReportsDirectory(context)
            val fileName = "Отчёт_${section.name}_${System.currentTimeMillis()}.pdf"
            val file = File(reportsDir, fileName)

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            val paint = Paint()
            paint.textSize = 12f

            var y = 50

            // Заголовок
            paint.isFakeBoldText = true
            paint.textSize = 18f
            canvas.drawText("Отчёт по секции ${section.name}", 50f, y.toFloat(), paint)
            y += 40

            // Общая информация
            paint.isFakeBoldText = false
            paint.textSize = 12f
            canvas.drawText("Количество захоронений: ${burials.size}", 50f, y.toFloat(), paint)
            y += 20
            canvas.drawText("Дата: ${
                SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(
                    Date()
                )}", 50f, y.toFloat(), paint)
            y += 30

            // Список захоронений
            paint.isFakeBoldText = true
            canvas.drawText("Список захоронений:", 50f, y.toFloat(), paint)
            y += 20
            paint.isFakeBoldText = false

            burials.forEach { burial ->
                if (y > 800) {
                    document.finishPage(page)
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    y = 50
                }

                val typeText = when (burial.burialType) {
                    "ordinary" -> "Обычное"
                    "military" -> "Воинское"
                    "famous" -> "Известного человека"
                    "family" -> "Семейное"
                    else -> burial.burialType
                }

                canvas.drawText("Ряд ${burial.rowNumber}, Место ${burial.placeNumber} - $typeText", 60f, y.toFloat(), paint)
                y += 15

                canvas.drawText("Ухоженное: ${if (burial.isCared) "Да" else "Нет"}, Ограда: ${if (burial.hasFence) "Да" else "Нет"}", 70f, y.toFloat(), paint)
                y += 20
            }

            document.finishPage(page)

            FileOutputStream(file).use { output ->
                document.writeTo(output)
            }
            document.close()

            file
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка генерации PDF: ${e.message}")
            null
        }
    }

    /**
     * Получение URI для файла
     */
    fun getUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /**
     * Проверка доступного места на диске
     */
    fun getAvailableSpace(context: Context): Long {
        val filesDir = context.filesDir
        val stat = StatFs(filesDir.path)
        return stat.availableBlocksLong * stat.blockSizeLong
    }

    /**
     * Удаление файла
     */
    fun deleteFile(file: File): Boolean {
        return try {
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка удаления файла: ${e.message}")
            false
        }
    }
}