package com.raman.verma.tripmmapp.data.models

data class TripStats(
    val totalSpent: Double,
    val budgetLimit: Double,
    val perPersonAverage: Double,
    val transactionCount: Int,
    val activeMemberCount: Int,
    val totalUnsettled: Double,
    val unsettledCount: Int,
    val lastTransactionDate: Long,
    val mostRecentDescription: String
)
