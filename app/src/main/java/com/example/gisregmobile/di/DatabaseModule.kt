package com.example.gisregmobile.di

import android.content.Context
import androidx.room.Room
import com.example.gisregmobile.data.local.database.BurialDatabase
import com.example.gisregmobile.data.local.database.dao.BurialDao
import com.example.gisregmobile.data.local.database.dao.SectionDao
import com.example.gisregmobile.data.local.database.dao.StructureDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt модуль для предоставления зависимостей базы данных
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): BurialDatabase {
        return Room.databaseBuilder(
            context,
            BurialDatabase::class.java,
            "burials.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideSectionDao(database: BurialDatabase): SectionDao {
        return database.sectionDao()
    }

    @Provides
    fun provideBurialDao(database: BurialDatabase): BurialDao {
        return database.burialDao()
    }

    @Provides
    fun provideStructureDao(database: BurialDatabase): StructureDao {
        return database.structureDao()
    }
}