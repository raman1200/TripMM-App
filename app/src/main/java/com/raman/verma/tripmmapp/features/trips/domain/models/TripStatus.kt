package com.raman.verma.tripmmapp.features.trips.domain.models

enum class TripStatus(val value: String) {
    UPCOMING("Upcoming"),
    ONGOING("Ongoing"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    fun isActive(): Boolean = this == UPCOMING || this == ONGOING

    companion object {
        fun fromValue(valueString: String): TripStatus {
            return entries.find { status ->
                status.value.equals(valueString, ignoreCase = true) ||
                        status.name.equals(valueString, ignoreCase = true)
            } ?: UPCOMING
        }
    }
}