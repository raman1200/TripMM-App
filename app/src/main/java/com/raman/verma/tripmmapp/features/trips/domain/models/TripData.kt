package com.raman.verma.tripmmapp.features.trips.domain.models


data class TripData(
    val id: Long = 0,
    val name: String,
    val createdAt: Long,
    val endAt: Long = 0,
    val status: TripStatus = TripStatus.UPCOMING,
)
