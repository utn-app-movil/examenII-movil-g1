package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchDao {
    @Query("SELECT * FROM tbl_exchanges")
    fun getAllFlow(): Flow<List<ExchEntity>>

    @Query("SELECT * FROM tbl_exchanges WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): ExchEntity?

    @Upsert
    suspend fun upsert(entity: ExchEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ExchEntity>)

    @Query("DELETE FROM tbl_exchanges WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
