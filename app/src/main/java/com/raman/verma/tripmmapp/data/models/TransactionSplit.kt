package com.raman.verma.tripmmapp.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_splits",
    foreignKeys = [
        ForeignKey(
            entity = TransactionData::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MemberData::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("transactionId"), Index("memberId")]
)
data class TransactionSplit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long = 0,
    val memberId: Long,
    val shareAmount: Double,
    val splitType: SplitType = SplitType.EQUAL,
)

enum class SplitType {
    EQUAL_SELECTED,
    EQUAL,
    CUSTOM,
    PERCENT
}