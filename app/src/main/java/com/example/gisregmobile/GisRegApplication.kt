package com.example.gisregmobile

import android.app.Application
import com.github.chrisbanes.photoview.BuildConfig
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Основной класс приложения
 */
@HiltAndroidApp
class GisRegApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Инициализация Timber для логирования
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("Application started")
    }
}