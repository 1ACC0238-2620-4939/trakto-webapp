package pe.trako.traktoroute.tracking.domain.model

data class Tracking(
    val trackingId: String,
    val tripId: String,                          // en el backend se llama tripReferenceId
    val status: TrackingStatus,
    val lastPosition: PositionReport?,           // null si aún no se registró ninguna
    val stationaryPeriod: StationaryPeriod?,     // null si el vehículo se está moviendo
    val stops: List<TrackingStop>
) {
    val isActive: Boolean
        get() = status == TrackingStatus.ACTIVE

    val openStop: TrackingStop?
        get() = stops.firstOrNull { it.isOpen }
}