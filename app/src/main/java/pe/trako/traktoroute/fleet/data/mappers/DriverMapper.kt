package pe.trako.traktoroute.fleet.data.mappers

import pe.trako.traktoroute.fleet.data.remote.dto.driver.DriverResponseDto
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.model.DriverStatus

fun DriverResponseDto.toDomain(): Driver = Driver(
    driverId = driverId,
    profileId = profileId,
    licenseNumber = licenseNumber,
    status = DriverStatus.valueOf(status)
)