package pe.trako.traktoroute.fleet.domain.model

data class Vehicle(
    val vehicleId: String,
    val plateNumber: String,
    val capacity: Double,
    val status: VehicleStatus
) {
    val isActive: Boolean
        get() = status == VehicleStatus.ACTIVE
}