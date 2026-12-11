package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM tbl_appointments")
    fun getAllFlow(): Flow<List<AppEntity>>

    @Query("SELECT * FROM tbl_appointments WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): AppEntity?

    @Upsert
    suspend fun upsert(entity: AppEntity)

    @Upsert
    suspend fun upsertAll(entities: List<AppEntity>)

    @Query("DELETE FROM tbl_appointments WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
