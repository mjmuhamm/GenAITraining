package com.example.genaitraining.di

import com.example.genaitraining.data.repository.HotelRepositoryImpl
import com.example.genaitraining.data.repository.LiftRepositoryImpl
import com.example.genaitraining.data.repository.TrailRepositoryImpl
import com.example.genaitraining.domain.repository.HotelRepository
import com.example.genaitraining.domain.repository.LiftRepository
import com.example.genaitraining.domain.repository.TrailRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLiftRepository(
        liftRepositoryImpl: LiftRepositoryImpl
    ): LiftRepository

    @Binds
    @Singleton
    abstract fun bindTrailRepository(
        trailRepositoryImpl: TrailRepositoryImpl
    ): TrailRepository

    @Binds
    @Singleton
    abstract fun bindHotelRepository(
        hotelRepositoryImpl: HotelRepositoryImpl
    ): HotelRepository
}
