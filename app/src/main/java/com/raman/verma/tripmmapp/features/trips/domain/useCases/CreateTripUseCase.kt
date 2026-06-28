package com.raman.verma.tripmmapp.features.trips.domain.useCases

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.trips.domain.models.CreateTripRequest
import com.raman.verma.tripmmapp.features.trips.domain.repository.TripRepository
import javax.inject.Inject

class CreateTripUseCase @Inject constructor(private val tripRepository: TripRepository) {
    suspend operator fun invoke(
        request: CreateTripRequest
    ): DataResult<Long> {
        val trip = request.trip
        if (trip.name.isBlank()) {
            return DataResult.Failure(
                message = "The trip must have a valid title or name destination assigned.",
                throwable = IllegalArgumentException("Blank trip name")
            )
        }

        if (trip.endAt < trip.createdAt) {
            return DataResult.Failure(
                message = "The scheduled return date cannot physically occur prior to the starting date.",
                throwable = IllegalArgumentException("End date occurs before start date")
            )
        }

        return tripRepository.createTrip(request)
    }
}