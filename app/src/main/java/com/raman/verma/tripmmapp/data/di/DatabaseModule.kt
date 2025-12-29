package com.raman.verma.tripmmapp.data.di

import android.content.Context
import androidx.room.Room
import com.raman.verma.tripmmapp.data.db.AppDatabase
import com.raman.verma.tripmmapp.data.db.dao.TransactionDao
import com.raman.verma.tripmmapp.data.db.dao.TripDao
import com.raman.verma.tripmmapp.data.repository.TransactionRepository
import com.raman.verma.tripmmapp.data.repository.TripRepository
import com.raman.verma.tripmmapp.data.repository.impl.TransactionRepositoryImpl
import com.raman.verma.tripmmapp.data.repository.impl.TripRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "app_database"
        ).fallbackToDestructiveMigration(true).build()
    }

    @Provides
    @Singleton
    fun provideTripDao(database: AppDatabase) = database.getTripDao()

    @Provides
    @Singleton
    fun provideTripRepository(tripDao: TripDao): TripRepository {
        return TripRepositoryImpl(tripDao)
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: AppDatabase) = database.getTransactionDao()

    @Provides
    @Singleton
    fun provideTransactionRepository(transactionDao: TransactionDao): TransactionRepository {
        return TransactionRepositoryImpl(transactionDao)
    }
}