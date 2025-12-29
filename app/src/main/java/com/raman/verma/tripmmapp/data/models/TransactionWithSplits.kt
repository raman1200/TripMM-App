package com.raman.verma.tripmmapp.data.models

import androidx.room.Embedded
import androidx.room.Relation

data class TransactionWithSplits(
    @Embedded val transaction: TransactionData,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId"
    )
    val splits: List<TransactionSplit>
)
