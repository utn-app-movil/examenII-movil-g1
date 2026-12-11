package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MarkDao {
    @Query("SELECT * FROM tbl_marketing")
    fun getAllFlow(): Flow<List<MarkEntity>>

    @Query("SELECT * FROM tbl_marketing WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): MarkEntity?

    @Upsert
    suspend fun upsert(entity: MarkEntity)

    @Upsert
    suspend fun upsertAll(entities: List<MarkEntity>)

    @Query("DELETE FROM tbl_marketing WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
