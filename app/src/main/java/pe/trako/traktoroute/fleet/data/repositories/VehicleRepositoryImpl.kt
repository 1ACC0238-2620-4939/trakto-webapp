package pe.trako.traktoroute.fleet.data.repositories

import pe.trako.traktoroute.fleet.data.mappers.toDomain
import pe.trako.traktoroute.fleet.data.remote.VehicleApi
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehicleCapacityRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehiclePlateNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.CreateVehicleRequestDto
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import javax.inject.Inject

class VehicleRepositoryImpl
@Inject constructor(private val vehicleApi: VehicleApi) : VehicleRepository {

    override suspend fun getAll(): List<Vehicle> =
        vehicleApi.getAll().map { it.toDomain() }

    override suspend fun getById(vehicleId: String): Vehicle =
        vehicleApi.getById(vehicleId).toDomain()

    override suspend fun getByStatus(status: VehicleStatus): List<Vehicle> =
        vehicleApi.getByStatus(status.name).map { it.toDomain() }

    override suspend fun create(plateNumber: String, capacity: Double): Vehicle =
        vehicleApi.create(CreateVehicleRequestDto(plateNumber, capacity)).toDomain()

    override suspend fun changePlateNumber(vehicleId: String, plateNumber: String): Vehicle =
        vehicleApi.changePlateNumber(vehicleId, ChangeVehiclePlateNumberRequestDto(plateNumber)).toDomain()

    override suspend fun changeCapacity(vehicleId: String, capacity: Double): Vehicle =
        vehicleApi.changeCapacity(vehicleId, ChangeVehicleCapacityRequestDto(capacity)).toDomain()

    override suspend fun activate(vehicleId: String): Vehicle =
        vehicleApi.activate(vehicleId).toDomain()

    override suspend fun deactivate(vehicleId: String): Vehicle =
        vehicleApi.deactivate(vehicleId).toDomain()
}