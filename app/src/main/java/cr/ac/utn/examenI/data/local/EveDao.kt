package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface EveDao {
    @Query("SELECT * FROM tbl_events")
    fun getAllFlow(): Flow<List<EveEntity>>

    @Query("SELECT * FROM tbl_events WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): EveEntity?

    @Upsert
    suspend fun upsert(entity: EveEntity)

    @Upsert
    suspend fun upsertAll(entities: List<EveEntity>)

    @Query("DELETE FROM tbl_events WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
