package com.raman.verma.tripmmapp.data.models

data class MemberBalance(
    val memberId: Long,
    val memberName: String,
    val memberEmail: String,
    val totalPaid: Double,
    val totalShare: Double,
    val netBalance: Double,
    val transactionCount: Int,
    val timesPaid: Int
)