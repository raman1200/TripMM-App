package com.raman.verma.tripmmapp.data.models

/**
 * Represents a settlement payment that needs to be made
 */
data class Settlement(
    val fromMemberId: Long,
    val fromMemberName: String,
    val toMemberId: Long,
    val toMemberName: String,
    val amount: Double,
    val isSettled: Boolean = false
)