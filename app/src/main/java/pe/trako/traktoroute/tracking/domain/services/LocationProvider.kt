package pe.trako.traktoroute.tracking.domain.services

import pe.trako.traktoroute.tracking.domain.model.GeoLocation

interface LocationProvider {
    // null si no hay permiso, el GPS está apagado o no se pudo obtener
    suspend fun getCurrentLocation(): GeoLocation?
}