package com.raman.verma.tripmmapp.data.db.convertors

import androidx.room.TypeConverter
import com.raman.verma.tripmmapp.data.models.SplitType

class SplitTypeConverter {

    @TypeConverter
    fun fromSplitType(splitType: SplitType): String {
        return splitType.name
    }

    @TypeConverter
    fun toSplitType(value: String): SplitType {
        return try {
            SplitType.valueOf(value)
        } catch (e: IllegalArgumentException) {
            SplitType.EQUAL
        }
    }
}