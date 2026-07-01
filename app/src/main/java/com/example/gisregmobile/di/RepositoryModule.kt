package com.example.gisregmobile.di

import com.example.gisregmobile.data.repository.BurialRepository
import com.example.gisregmobile.data.repository.BurialRepositoryImpl
import com.example.gisregmobile.data.repository.SectionRepository
import com.example.gisregmobile.data.repository.SectionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt модуль для предоставления репозиториев
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBurialRepository(
        burialRepositoryImpl: BurialRepositoryImpl
    ): BurialRepository

    @Binds
    @Singleton
    abstract fun bindSectionRepository(
        sectionRepositoryImpl: SectionRepositoryImpl
    ): SectionRepository
}