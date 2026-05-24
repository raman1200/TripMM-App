package com.raman.verma.tripmmapp.data.models

/**
 * Summary of settlements for a trip
 */
data class SettlementSummary(
    val totalUnsettled: Double,
    val settlements: List<Settlement>,
    val settledCount: Int,
    val pendingCount: Int
)