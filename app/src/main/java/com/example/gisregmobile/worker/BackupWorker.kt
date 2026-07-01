package com.example.gisregmobile.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.gisregmobile.utils.DateUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Worker для создания резервной копии базы данных
 */
@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted private val workerParams: WorkerParameters,
    private val dateUtils: DateUtils
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Timber.d("Начало создания резервной копии")

            // Путь к базе данных
            val dbPath = context.getDatabasePath("burials.db").absolutePath

            // Путь к папке с фото
            val photosDir = File(context.filesDir, "photos")

            // Создаём папку для бэкапов
            val backupDir = File(context.getExternalFilesDir(null), "backups")
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            // Имя файла бэкапа
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val backupFile = File(backupDir, "backup_$timestamp.zip")

            // Создаём ZIP архив
            ZipOutputStream(FileOutputStream(backupFile)).use { zipOut ->
                // Добавляем базу данных
                if (File(dbPath).exists()) {
                    addToZip(zipOut, File(dbPath), "burials.db")
                }

                // Добавляем папку с фото
                if (photosDir.exists() && photosDir.isDirectory) {
                    photosDir.listFiles()?.forEach { photoFile ->
                        addToZip(zipOut, photoFile, "photos/${photoFile.name}")
                    }
                }
            }

            Timber.d("Резервная копия создана: ${backupFile.absolutePath}")

            // Удаляем старые бэкапы (оставляем последние 10)
            cleanupOldBackups(backupDir)

            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "Ошибка создания резервной копии")
            Result.failure()
        }
    }

    /**
     * Добавление файла в ZIP архив
     */
    private fun addToZip(zipOut: ZipOutputStream, file: File, entryName: String) {
        val entry = ZipEntry(entryName)
        zipOut.putNextEntry(entry)

        FileInputStream(file).use { input ->
            input.copyTo(zipOut)
        }

        zipOut.closeEntry()
    }

    /**
     * Удаление старых бэкапов
     */
    private fun cleanupOldBackups(backupDir: File) {
        val backups = backupDir.listFiles()
            ?.filter { it.name.startsWith("backup_") && it.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()

        // Удаляем все, кроме последних 10
        if (backups.size > 10) {
            backups.drop(10).forEach { oldBackup ->
                oldBackup.delete()
                Timber.d("Удалён старый бэкап: ${oldBackup.name}")
            }
        }
    }
}