package pe.trako.traktoroute.places.data.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pe.trako.traktoroute.places.data.local.PlaceDao
import pe.trako.traktoroute.places.data.mappers.toDomain
import pe.trako.traktoroute.places.data.mappers.toEntity
import pe.trako.traktoroute.places.domain.model.Place
import pe.trako.traktoroute.places.domain.repositories.PlaceRepository
import javax.inject.Inject

class PlaceRepositoryImpl
@Inject constructor(private val placeDao: PlaceDao) : PlaceRepository {

    override fun observeAll(): Flow<List<Place>> =
        placeDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun save(place: Place) =
        placeDao.upsert(place.toEntity())

    override suspend fun delete(placeId: Long) =
        placeDao.deleteById(placeId)
}