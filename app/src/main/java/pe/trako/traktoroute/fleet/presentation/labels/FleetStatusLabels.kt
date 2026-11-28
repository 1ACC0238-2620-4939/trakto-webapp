package pe.trako.traktoroute.fleet.presentation.labels

import pe.trako.traktoroute.fleet.domain.model.DriverStatus
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus

val DriverStatus.label: String
    get() = when (this) {
        DriverStatus.ACTIVE -> "Activo"
        DriverStatus.INACTIVE -> "Inactivo"
    }

val VehicleStatus.label: String
    get() = when (this) {
        VehicleStatus.ACTIVE -> "Activo"
        VehicleStatus.INACTIVE -> "Inactivo"
        VehicleStatus.MAINTENANCE -> "En mantenimiento"
    }