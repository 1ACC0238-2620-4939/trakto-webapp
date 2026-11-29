package pe.trako.traktoroute.places.domain.model

data class Place(
    val id: Long = 0,          // 0 = lugar nuevo; Room asigna el id al guardarlo
    val name: String,          // "Almacén central"
    val address: String,       // "Av. Argentina 1234, Lima"
    val latitude: Double,
    val longitude: Double
)