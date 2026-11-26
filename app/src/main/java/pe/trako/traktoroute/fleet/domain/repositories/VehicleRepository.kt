package pe.trako.traktoroute.fleet.domain.repositories

import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus

interface VehicleRepository {

    // Querys
    suspend fun getAll(): List<Vehicle>
    suspend fun getById(vehicleId: String): Vehicle
    suspend fun getByStatus(status: VehicleStatus): List<Vehicle>

    // Commands
    suspend fun create(plateNumber: String, capacity: Double): Vehicle
    suspend fun changePlateNumber(vehicleId: String, plateNumber: String): Vehicle
    suspend fun changeCapacity(vehicleId: String, capacity: Double): Vehicle
    suspend fun activate(vehicleId: String): Vehicle
    suspend fun deactivate(vehicleId: String): Vehicle
}