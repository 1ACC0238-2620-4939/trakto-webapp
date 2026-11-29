package pe.trako.traktoroute.places.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    // Flow: Room vuelve a emitir la lista cada vez que la tabla cambia
    @Query("SELECT * FROM places ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<PlaceEntity>>

    // Inserta si es nuevo (id = 0) o actualiza si ya existe
    @Upsert
    suspend fun upsert(place: PlaceEntity)

    @Query("DELETE FROM places WHERE id = :placeId")
    suspend fun deleteById(placeId: Long)
}