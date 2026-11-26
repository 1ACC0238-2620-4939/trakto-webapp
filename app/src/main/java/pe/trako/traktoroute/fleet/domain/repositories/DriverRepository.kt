package pe.trako.traktoroute.fleet.domain.repositories

import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.model.DriverStatus

interface DriverRepository {

    // Query
    suspend fun getAll(): List<Driver>
    suspend fun getById(driverId: String): Driver
    suspend fun getByProfileId(profileId: String): Driver
    suspend fun getByStatus(status: DriverStatus): List<Driver>

    // Commands
    suspend fun create(profileId: String, licenseNumber: String): Driver
    suspend fun changeLicenseNumber(driverId: String, licenseNumber: String): Driver
    suspend fun activate(driverId: String): Driver
    suspend fun deactivate(driverId: String): Driver
}