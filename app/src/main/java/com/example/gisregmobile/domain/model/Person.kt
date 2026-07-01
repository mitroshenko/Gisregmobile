package com.example.gisregmobile.domain.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Информация о человеке
 */
data class Person(
    val lastName: String?,
    val firstName: String?,
    val middleName: String?,
    val birthDate: Long?,
    val deathDate: Long?,
    val burialDate: Long?
) {
    /**
     * Полное имя (Фамилия Имя Отчество)
     */
    val fullName: String
        get() = listOfNotNull(lastName, firstName, middleName)
            .joinToString(" ")
            .ifEmpty { "Неизвестно" }

    /**
     * Краткое имя (Фамилия И.О.)
     */
    val shortName: String?
        get() {
            if (lastName.isNullOrBlank()) return null
            val initials = listOfNotNull(
                firstName?.firstOrNull()?.toString()?.uppercase(),
                middleName?.firstOrNull()?.toString()?.uppercase()
            ).joinToString("")
            return if (initials.isNotEmpty()) "$lastName $initials." else lastName
        }

    /**
     * Годы жизни для отображения
     */
    val lifeDates: String?
        get() {
            val birth = birthDate?.formatDate() ?: "?"
            val death = deathDate?.formatDate() ?: "?"
            return if (birth != "?" || death != "?") "$birth - $death" else null
        }

    /**
     * Дата захоронения для отображения
     */
    val burialDateFormatted: String?
        get() = burialDate?.formatDate()

    /**
     * Возраст (если известны даты рождения и смерти)
     */
    val age: Int?
        get() {
            if (birthDate == null || deathDate == null) return null
            val birthCal = Calendar.getInstance().apply { timeInMillis = birthDate }
            val deathCal = Calendar.getInstance().apply { timeInMillis = deathDate }
            var age = deathCal.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
            if (deathCal.get(Calendar.DAY_OF_YEAR) < birthCal.get(Calendar.DAY_OF_YEAR)) {
                age--
            }
            return age
        }

    /**
     * Возраст для отображения
     */
    val ageText: String?
        get() = age?.let { "$it лет" }

    private fun Long.formatDate(): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        return sdf.format(Date(this))
    }

    /**
     * Проверка наличия данных
     */
    val hasAnyInfo: Boolean
        get() = !lastName.isNullOrBlank() ||
                !firstName.isNullOrBlank() ||
                !middleName.isNullOrBlank() ||
                birthDate != null ||
                deathDate != null
}