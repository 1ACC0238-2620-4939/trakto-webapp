package pe.trako.traktoroute.fleet.domain.model

data class Driver(
    val driverId: String,
    val profileId: String,
    val licenseNumber: String,
    val status: DriverStatus
) {
    val isActive: Boolean
        get() = status == DriverStatus.ACTIVE
}