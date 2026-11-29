package pe.trako.traktoroute.core.data.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import pe.trako.traktoroute.places.data.local.PlaceDao
import pe.trako.traktoroute.places.data.local.PlaceEntity

@Database(
    entities = [PlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao
}