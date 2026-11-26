package pe.trako.traktoroute.fleet.data.repositories

import pe.trako.traktoroute.fleet.data.mappers.toDomain
import pe.trako.traktoroute.fleet.data.remote.DriverApi
import pe.trako.traktoroute.fleet.data.remote.dto.driver.ChangeDriverLicenseNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.driver.CreateDriverRequestDto
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.model.DriverStatus
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import javax.inject.Inject

class DriverRepositoryImpl
@Inject constructor(private val driverApi: DriverApi) : DriverRepository {

    override suspend fun getAll(): List<Driver> =
        driverApi.getAll().map { it.toDomain() }

    override suspend fun getById(driverId: String): Driver =
        driverApi.getById(driverId).toDomain()

    override suspend fun getByProfileId(profileId: String): Driver =
        driverApi.getByProfileId(profileId).toDomain()

    override suspend fun getByStatus(status: DriverStatus): List<Driver> =
        driverApi.getByStatus(status.name).map { it.toDomain() }

    override suspend fun create(profileId: String, licenseNumber: String): Driver =
        driverApi.create(CreateDriverRequestDto(profileId, licenseNumber)).toDomain()

    override suspend fun changeLicenseNumber(driverId: String, licenseNumber: String): Driver =
        driverApi.changeLicenseNumber(driverId, ChangeDriverLicenseNumberRequestDto(licenseNumber)).toDomain()

    override suspend fun activate(driverId: String): Driver =
        driverApi.activate(driverId).toDomain()

    override suspend fun deactivate(driverId: String): Driver =
        driverApi.deactivate(driverId).toDomain()
}