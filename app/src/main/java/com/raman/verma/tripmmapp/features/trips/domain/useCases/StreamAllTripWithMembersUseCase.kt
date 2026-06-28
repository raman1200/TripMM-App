package com.raman.verma.tripmmapp.features.trips.domain.useCases

import com.raman.verma.tripmmapp.features.trips.domain.repository.TripRepository
import javax.inject.Inject

class StreamAllTripWithMembersUseCase @Inject constructor(private val tripRepository: TripRepository) {
    operator fun invoke() = tripRepository.streamAllTripWithMembers()
}