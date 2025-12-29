package com.raman.verma.tripmmapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.raman.verma.tripmmapp.data.db.convertors.SplitTypeConverter
import com.raman.verma.tripmmapp.data.db.dao.TransactionDao
import com.raman.verma.tripmmapp.data.db.dao.TripDao
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TripData

@Database(
    entities = [TripData::class, MemberData::class, TransactionData::class, TransactionSplit::class],
    version = 1
)
@TypeConverters(SplitTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun getTripDao(): TripDao

    abstract fun getTransactionDao(): TransactionDao
}