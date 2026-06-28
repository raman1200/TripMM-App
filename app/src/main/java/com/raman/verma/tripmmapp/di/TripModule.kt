package com.raman.verma.tripmmapp.di

import com.raman.verma.tripmmapp.core.data.local.AppDatabase
import com.raman.verma.tripmmapp.features.trips.data.local.TripDao
import com.raman.verma.tripmmapp.features.trips.data.local.TripLocalDataSource
import com.raman.verma.tripmmapp.features.trips.data.local.TripLocalDataSourceImpl
import com.raman.verma.tripmmapp.features.trips.data.repository.TripRepositoryImpl
import com.raman.verma.tripmmapp.features.trips.domain.repository.TripRepository
import com.raman.verma.tripmmapp.features.trips.domain.useCases.CreateTripUseCase
import com.raman.verma.tripmmapp.features.trips.domain.useCases.StreamAllTripWithMembersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TripModule {

    @Singleton
    @Provides
    fun provideTripDao(appDatabase: AppDatabase): TripDao {
        return appDatabase.getTripDao()
    }

    @Singleton
    @Provides
    fun provideTripLocalDataSource(tripDao: TripDao): TripLocalDataSource {
        return TripLocalDataSourceImpl(tripDao = tripDao)
    }

    @Singleton
    @Provides
    fun provideTripRepository(tripLocalDataSource: TripLocalDataSource): TripRepository {
        return TripRepositoryImpl(tripLocalDataSource = tripLocalDataSource)
    }

    @Singleton
    @Provides
    fun provideCreateTripUseCase(tripRepository: TripRepository) = CreateTripUseCase(tripRepository)

    @Singleton
    @Provides
    fun provideStreamAllTripWithMembersUseCase(tripRepository: TripRepository) = StreamAllTripWithMembersUseCase(tripRepository)

}