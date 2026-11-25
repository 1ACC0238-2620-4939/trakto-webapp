package pe.trako.traktoroute.fleet.presentation.navigation
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object DriverList : NavKey

@Serializable
data object DriverForm : NavKey

@Serializable
data class DriverDetail(val driverId: String) : NavKey


@Serializable
data object VehicleList : NavKey

@Serializable
data object VehicleForm : NavKey

@Serializable
data class VehicleDetail(val vehicleId: String) : NavKey