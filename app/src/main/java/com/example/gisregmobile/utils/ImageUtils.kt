package com.example.gisregmobile.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.destination
import id.zelory.compressor.constraint.quality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Утилиты для работы с изображениями
 */
@Singleton
class ImageUtils @Inject constructor() {

    /**
     * Сжатие и сохранение изображения
     */
    suspend fun compressAndSave(
        context: Context,
        sourceFile: File,
        quality: Int = 80,
        maxWidth: Int = 2048,
        maxHeight: Int = 2048
    ): File? = withContext(Dispatchers.IO) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "IMG_$timestamp.jpg"
            val destinationFile = File(context.filesDir, "photos/$fileName")

            // Создаём директорию если нет
            destinationFile.parentFile?.mkdirs()

            // Сжимаем изображение
            Compressor.compress(context, sourceFile) {
                default(width = maxWidth, height = maxHeight)
                quality(quality)
                destination(destinationFile)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Создание превью изображения
     */
    fun createThumbnail(sourcePath: String, thumbnailPath: String, size: Int = 200): Boolean {
        return try {
            val bitmap = decodeSampledBitmapFromFile(sourcePath, size, size)
            val thumbnailFile = File(thumbnailPath)

            FileOutputStream(thumbnailFile).use { output ->
                bitmap?.compress(Bitmap.CompressFormat.JPEG, 70, output)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Декодирование с учётом размера
     */
    private fun decodeSampledBitmapFromFile(
        filePath: String,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
            BitmapFactory.decodeFile(filePath, this)

            inSampleSize = calculateInSampleSize(this, reqWidth, reqHeight)
            inJustDecodeBounds = false
        }

        return BitmapFactory.decodeFile(filePath, options)
    }

    /**
     * Расчёт коэффициента масштабирования
     */
    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val (width, height) = options.outWidth to options.outHeight
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while (halfHeight / inSampleSize >= reqHeight &&
                halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

    /**
     * Исправление поворота изображения
     */
    fun rotateImageIfRequired(filePath: String): Boolean {
        return try {
            val exif = ExifInterface(filePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val rotation = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            if (rotation != 0f) {
                val bitmap = BitmapFactory.decodeFile(filePath)
                val matrix = Matrix().apply { postRotate(rotation) }
                val rotatedBitmap = Bitmap.createBitmap(
                    bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
                )

                FileOutputStream(filePath).use { output ->
                    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
                }

                bitmap.recycle()
                rotatedBitmap.recycle()
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Получение размеров изображения
     */
    fun getImageSize(filePath: String): Pair<Int, Int>? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
                BitmapFactory.decodeFile(filePath, this)
            }
            options.outWidth to options.outHeight
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Удаление файла изображения с диска
     */
    fun deleteImageFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Получение размера файла в байтах
     */
    fun getFileSize(filePath: String): Long {
        return try {
            File(filePath).length()
        } catch (e: Exception) {
            0L
        }
    }

    /**
     * Форматирование размера файла для отображения
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes Б"
            bytes < 1024 * 1024 -> "${bytes / 1024} КБ"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} МБ"
            else -> "${bytes / (1024 * 1024 * 1024)} ГБ"
        }
    }
}