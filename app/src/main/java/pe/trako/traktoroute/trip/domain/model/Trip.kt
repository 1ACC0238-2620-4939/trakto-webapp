package pe.trako.traktoroute.trip.domain.model

data class Trip(
    val tripId: String,
    val driverId: String,
    val vehicleId: String,
    val origin: TripLocation,
    val destination: TripLocation,
    val status: TripStatus,
    val schedule: TripSchedule,
    val routePlan: TripRoutePlan
) {
    // Mismas reglas que el agregado Trip del backend: sirven para habilitar botones.
    // El backend sigue siendo quien valida de verdad.
    val canStart: Boolean
        get() = status == TripStatus.SCHEDULED

    val canComplete: Boolean
        get() = status == TripStatus.IN_PROGRESS

    val canCancel: Boolean
        get() = status == TripStatus.SCHEDULED || status == TripStatus.IN_PROGRESS
}