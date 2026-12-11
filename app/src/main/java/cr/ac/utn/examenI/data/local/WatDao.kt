package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WatDao {
    @Query("SELECT * FROM tbl_water_readings")
    fun getAllFlow(): Flow<List<WatEntity>>

    @Query("SELECT * FROM tbl_water_readings WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): WatEntity?

    @Upsert
    suspend fun upsert(entity: WatEntity)

    @Upsert
    suspend fun upsertAll(entities: List<WatEntity>)

    @Query("DELETE FROM tbl_water_readings WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
