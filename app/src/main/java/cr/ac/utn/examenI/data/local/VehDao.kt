package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VehDao {
    @Query("SELECT * FROM tbl_vehicles")
    fun getAllFlow(): Flow<List<VehEntity>>

    @Query("SELECT * FROM tbl_vehicles WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): VehEntity?

    @Upsert
    suspend fun upsert(entity: VehEntity)

    @Upsert
    suspend fun upsertAll(entities: List<VehEntity>)

    @Query("DELETE FROM tbl_vehicles WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
