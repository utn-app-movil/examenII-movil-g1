package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RecruDao {
    @Query("SELECT * FROM tbl_recruitment")
    fun getAllFlow(): Flow<List<RecruEntity>>

    @Query("SELECT * FROM tbl_recruitment WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): RecruEntity?

    @Upsert
    suspend fun upsert(entity: RecruEntity)

    @Upsert
    suspend fun upsertAll(entities: List<RecruEntity>)

    @Query("DELETE FROM tbl_recruitment WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
