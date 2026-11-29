package pe.trako.traktoroute.places.data.mappers

import pe.trako.traktoroute.places.data.local.PlaceEntity
import pe.trako.traktoroute.places.domain.model.Place

fun PlaceEntity.toDomain(): Place = Place(
    id = id,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude
)

fun Place.toEntity(): PlaceEntity = PlaceEntity(
    id = id,
    name = name.trim(),
    address = address.trim(),
    latitude = latitude,
    longitude = longitude
)