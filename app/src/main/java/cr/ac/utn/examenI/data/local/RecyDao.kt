package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RecyDao {
    @Query("SELECT * FROM tbl_recycling")
    fun getAllFlow(): Flow<List<RecyEntity>>

    @Query("SELECT * FROM tbl_recycling WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): RecyEntity?

    @Upsert
    suspend fun upsert(entity: RecyEntity)

    @Upsert
    suspend fun upsertAll(entities: List<RecyEntity>)

    @Query("DELETE FROM tbl_recycling WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
