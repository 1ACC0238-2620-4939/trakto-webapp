package pe.trako.traktoroute.trip.data.mappers


import pe.trako.traktoroute.trip.data.remote.dto.TripResponseDto
import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.model.TripLocation
import pe.trako.traktoroute.trip.domain.model.TripRoutePlan
import pe.trako.traktoroute.trip.domain.model.TripSchedule
import pe.trako.traktoroute.trip.domain.model.TripStatus
import java.time.Instant

// El response viene plano; aquí lo agrupamos en value objects
fun TripResponseDto.toDomain(): Trip = Trip(
    tripId = tripId,
    driverId = driverId,
    vehicleId = vehicleId,
    origin = TripLocation(
        address = originAddress,
        latitude = originLatitude,
        longitude = originLongitude
    ),
    destination = TripLocation(
        address = destinationAddress,
        latitude = destinationLatitude,
        longitude = destinationLongitude
    ),
    status = TripStatus.valueOf(status),
    schedule = TripSchedule(
        scheduledAt = Instant.parse(scheduledAt),
        startedAt = startedAt?.let(Instant::parse),
        completedAt = completedAt?.let(Instant::parse),
        cancelledAt = cancelledAt?.let(Instant::parse)
    ),
    routePlan = TripRoutePlan(
        distanceKm = distanceKm,
        durationMinutes = durationMinutes,
        encodedPolyline = routeReference,
        calculatedAt = Instant.parse(calculatedAt)
    )
)