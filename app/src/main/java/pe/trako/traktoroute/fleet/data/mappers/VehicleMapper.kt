package pe.trako.traktoroute.fleet.data.mappers

import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.VehicleResponseDto
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus

fun VehicleResponseDto.toDomain(): Vehicle = Vehicle(
    vehicleId = vehicleId,
    plateNumber = plateNumber,
    capacity = capacity,
    status = VehicleStatus.valueOf(status)
)