package com.raman.verma.tripmmapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.raman.verma.tripmmapp.features.members.data.local.MemberDao
import com.raman.verma.tripmmapp.features.members.data.model.MemberEntity
import com.raman.verma.tripmmapp.features.trips.data.local.TripDao
import com.raman.verma.tripmmapp.features.trips.data.model.TripEntity

@Database(entities = [TripEntity::class, MemberEntity::class, ], version = 1)
abstract class AppDatabase: RoomDatabase() {
    abstract fun getTripDao(): TripDao

    abstract fun getMemberDao(): MemberDao
}