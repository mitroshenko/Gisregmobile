package com.example.gisregmobile.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Утилиты для работы с датами
 */
@Singleton
class DateUtils @Inject constructor() {

    companion object {
        const val FORMAT_DATE_TIME = "dd.MM.yyyy HH:mm"
        const val FORMAT_DATE = "dd.MM.yyyy"
        const val FORMAT_TIME = "HH:mm"
        const val FORMAT_FILE = "yyyyMMdd_HHmmss"
        const val FORMAT_REPORT = "dd MMMM yyyy"
    }

    /**
     * Форматирование даты
     */
    fun formatDate(timestamp: Long, format: String = FORMAT_DATE_TIME): String {
        val sdf = SimpleDateFormat(format, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Парсинг даты
     */
    fun parseDate(dateString: String, format: String = FORMAT_DATE): Date? {
        return try {
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            sdf.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Получение текущего timestamp
     */
    fun getCurrentTimestamp(): Long {
        return System.currentTimeMillis()
    }

    /**
     * Получение даты для имени файла
     */
    fun getDateForFileName(): String {
        val sdf = SimpleDateFormat(FORMAT_FILE, Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * Форматирование для отчётов
     */
    fun formatForReport(timestamp: Long): String {
        val sdf = SimpleDateFormat(FORMAT_REPORT, Locale("ru"))
        return sdf.format(Date(timestamp))
    }

    /**
     * Получение возраста по датам рождения и смерти
     */
    fun calculateAge(birthDate: String?, deathDate: String?): String? {
        if (birthDate.isNullOrBlank()) return null

        val birth = parseDate(birthDate, FORMAT_DATE) ?: return null
        val death = if (!deathDate.isNullOrBlank()) {
            parseDate(deathDate, FORMAT_DATE) ?: Date()
        } else {
            Date()
        }

        val calBirth = Calendar.getInstance().apply { time = birth }
        val calDeath = Calendar.getInstance().apply { time = death }

        var years = calDeath.get(Calendar.YEAR) - calBirth.get(Calendar.YEAR)

        if (calDeath.get(Calendar.DAY_OF_YEAR) < calBirth.get(Calendar.DAY_OF_YEAR)) {
            years--
        }

        return "$years лет"
    }

    /**
     * Проверка валидности даты
     */
    fun isValidDate(dateString: String): Boolean {
        return try {
            val sdf = SimpleDateFormat(FORMAT_DATE, Locale.getDefault())
            sdf.isLenient = false
            sdf.parse(dateString)
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Конвертация даты из одного формата в другой
     */
    fun convertDate(dateString: String, fromFormat: String, toFormat: String): String? {
        return try {
            val sdfFrom = SimpleDateFormat(fromFormat, Locale.getDefault())
            val sdfTo = SimpleDateFormat(toFormat, Locale.getDefault())
            val date = sdfFrom.parse(dateString)
            date?.let { sdfTo.format(it) }
        } catch (e: Exception) {
            null
        }
    }
}