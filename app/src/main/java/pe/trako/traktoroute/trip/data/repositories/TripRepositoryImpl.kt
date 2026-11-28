package pe.trako.traktoroute.trip.data.repositories

import pe.trako.traktoroute.trip.data.mappers.toDomain
import pe.trako.traktoroute.trip.data.remote.TripApi
import pe.trako.traktoroute.trip.data.remote.dto.CancelTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.CompleteTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.CreateTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.StartTripRequestDto
import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.model.TripLocation
import pe.trako.traktoroute.trip.domain.model.TripStatus
import pe.trako.traktoroute.trip.domain.repositories.TripRepository
import retrofit2.HttpException
import retrofit2.Response
import java.time.Instant
import javax.inject.Inject

class TripRepositoryImpl
@Inject constructor(private val tripApi: TripApi) : TripRepository {

    override suspend fun getAll(): List<Trip> =
        tripApi.getAll().map { it.toDomain() }

    override suspend fun getById(tripId: String): Trip =
        tripApi.getById(tripId).toDomain()

    override suspend fun getByStatus(status: TripStatus): List<Trip> =
        tripApi.getByStatus(status.name).map { it.toDomain() }

    override suspend fun create(
        driverId: String,
        vehicleId: String,
        origin: TripLocation,
        destination: TripLocation,
        scheduledAt: Instant
    ): String = tripApi.create(
        CreateTripRequestDto(
            driverId = driverId,
            vehicleId = vehicleId,
            originAddress = origin.address,
            originLatitude = origin.latitude,
            originLongitude = origin.longitude,
            destinationAddress = destination.address,
            destinationLatitude = destination.latitude,
            destinationLongitude = destination.longitude,
            scheduledAt = scheduledAt.toString()     // ISO: "2026-11-28T17:00:00Z"
        )
    ).tripId

    override suspend fun start(tripId: String, startedAt: Instant) =
        tripApi.start(tripId, StartTripRequestDto(startedAt.toString())).orThrow()

    override suspend fun complete(tripId: String, completedAt: Instant) =
        tripApi.complete(tripId, CompleteTripRequestDto(completedAt.toString())).orThrow()

    override suspend fun cancel(tripId: String, cancelledAt: Instant) =
        tripApi.cancel(tripId, CancelTripRequestDto(cancelledAt.toString())).orThrow()

    // Con Response<Unit> Retrofit no lanza error en 4xx/5xx: lo lanzamos nosotros
    // para que toUserMessage() lea el mensaje del backend igual que en fleet
    private fun Response<Unit>.orThrow() {
        if (!isSuccessful) throw HttpException(this)
    }
}