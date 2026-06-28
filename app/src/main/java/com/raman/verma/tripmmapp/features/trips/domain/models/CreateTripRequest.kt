package com.raman.verma.tripmmapp.features.trips.domain.models

data class CreateTripRequest(
    val trip: TripData,
    val memberIds: List<Long>
)