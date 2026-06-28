package com.raman.verma.tripmmapp.features.members.domain.models

data class MemberData(
    val id: Long = 0,
    val name: String,
    val email: String = "",
    val phone: String = "",
)