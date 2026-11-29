package pe.trako.traktoroute.places.domain.repositories

import kotlinx.coroutines.flow.Flow
import pe.trako.traktoroute.places.domain.model.Place

interface PlaceRepository {

    // Queries: Flow que se actualiza solo cuando cambia la tabla
    fun observeAll(): Flow<List<Place>>

    // Commands
    suspend fun save(place: Place)
    suspend fun delete(placeId: Long)
}