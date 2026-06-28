package com.raman.verma.tripmmapp.features.trips.data.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.raman.verma.tripmmapp.features.members.data.model.MemberEntity

data class TripWithMembersRoom(
    @Embedded
    val trip: TripEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            TripMemberCrossRef::class,
            parentColumn = "tripId",
            entityColumn = "memberId"
            )
    )
    val members: List<MemberEntity>
)