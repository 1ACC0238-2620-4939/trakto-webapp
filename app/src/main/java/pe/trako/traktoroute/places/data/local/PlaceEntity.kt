package pe.trako.traktoroute.places.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey


// La tabla "places" en SQLite
@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,   // 0 = Room asigna el id
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)