package com.example.gisregmobile.utils

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Утилиты для валидации данных
 */
@Singleton
class ValidationUtils @Inject constructor() {

    /**
     * Проверка валидности строки
     */
    fun isValidString(value: String?): Boolean {
        return !value.isNullOrBlank()
    }

    /**
     * Проверка валидности числа ряда
     */
    fun isValidRowNumber(rowNumber: Int?): Boolean {
        return rowNumber != null && rowNumber > 0
    }

    /**
     * Проверка валидности номера места
     */
    fun isValidPlaceNumber(placeNumber: Int?): Boolean {
        return placeNumber != null && placeNumber > 0
    }

    /**
     * Проверка валидности имени
     */
    fun isValidName(name: String?): Boolean {
        if (name.isNullOrBlank()) return false
        // Имя должно содержать только буквы и дефис
        return name.matches(Regex("^[а-яА-ЯёЁa-zA-Z-]+$"))
    }

    /**
     * Проверка валидности фамилии
     */
    fun isValidSurname(surname: String?): Boolean {
        if (surname.isNullOrBlank()) return false
        return surname.matches(Regex("^[а-яА-ЯёЁa-zA-Z-]+$"))
    }

    /**
     * Проверка валидности отчества
     */
    fun isValidPatronymic(patronymic: String?): Boolean {
        // Отчество может быть пустым
        if (patronymic.isNullOrBlank()) return true
        return patronymic.matches(Regex("^[а-яА-ЯёЁa-zA-Z-]+$"))
    }

    /**
     * Проверка валидности размера захоронения
     */
    fun isValidSize(size: String?): Boolean {
        if (size.isNullOrBlank()) return true // Размер не обязателен

        // Формат: Число x Число (например: 2x1.5)
        return size.matches(Regex("^\\d+(\\.\\d+)?[xXхХ]\\d+(\\.\\d+)?$"))
    }

    /**
     * Проверка валидности URL сервера
     */
    fun isValidUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false

        return try {
            val pattern = Regex("^(http|https)://[a-zA-Z0-9.-]+(/.*)?$")
            pattern.matches(url)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Проверка валидности порта
     */
    fun isValidPort(port: String?): Boolean {
        if (port.isNullOrBlank()) return false

        return try {
            val portNumber = port.toInt()
            portNumber in 1..65535
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Проверка валидности API ключа
     */
    fun isValidApiKey(apiKey: String?): Boolean {
        return !apiKey.isNullOrBlank() && apiKey.length >= 16
    }

    /**
     * Проверка валидности формата даты (дд.мм.гггг)
     */
    fun isValidDateFormat(date: String?): Boolean {
        if (date.isNullOrBlank()) return true // Дата не обязательна

        return try {
            val parts = date.split(".")
            if (parts.size != 3) return false

            val day = parts[0].toInt()
            val month = parts[1].toInt()
            val year = parts[2].toInt()

            day in 1..31 && month in 1..12 && year in 1800..2100
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Очистка строки от лишних пробелов
     */
    fun cleanString(value: String?): String {
        return value?.trim()?.replace(Regex("\\s+"), " ") ?: ""
    }

    /**
     * Капитализация первой буквы
     */
    fun capitalizeFirstLetter(value: String?): String {
        if (value.isNullOrBlank()) return ""

        return value.lowercase().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
    }
}