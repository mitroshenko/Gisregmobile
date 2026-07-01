package com.example.gisregmobile.di

import android.content.Context
import androidx.worker.WorkManager
import com.example.gisregmobile.worker.WorkManagerHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt модуль для WorkManager
 */
@Module
@InstallIn(SingletonComponent::class)
object WorkerModule {

    @Provides
    @Singleton
    fun provideWorkManager(
        @ApplicationContext context: Context
    ): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideWorkManagerHelper(
        @ApplicationContext context: Context
    ): WorkManagerHelper {
        return WorkManagerHelper(context)
    }
}