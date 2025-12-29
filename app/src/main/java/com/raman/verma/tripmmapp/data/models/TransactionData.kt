package com.raman.verma.tripmmapp.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = TripData::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MemberData::class,
            parentColumns = ["id"],
            childColumns = ["payerId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index("tripId"), Index("payerId")]
)
data class TransactionData(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long = 0,
    val description: String,
    val totalAmount: Double,
    val payerId: Long, // Fk to member who paid
    val splitType: SplitType = SplitType.EQUAL,
    val createdAt: Long = System.currentTimeMillis(),
)