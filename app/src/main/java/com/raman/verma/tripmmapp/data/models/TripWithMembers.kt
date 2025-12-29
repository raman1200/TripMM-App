package com.raman.verma.tripmmapp.data.models

import android.os.Parcelable
import androidx.room.Embedded
import androidx.room.Relation
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class TripWithMembers(
    @Embedded val trip: TripData,
    @Relation(
        parentColumn = "id",
        entityColumn = "tripId"
    )
    val members: List<MemberData>
) : Parcelable
