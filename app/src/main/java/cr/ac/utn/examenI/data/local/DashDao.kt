package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DashDao {
    @Query("SELECT * FROM tbl_dashboard")
    fun getAllFlow(): Flow<List<DashEntity>>

    @Query("SELECT * FROM tbl_dashboard WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): DashEntity?

    @Upsert
    suspend fun upsert(entity: DashEntity)

    @Upsert
    suspend fun upsertAll(entities: List<DashEntity>)

    @Query("DELETE FROM tbl_dashboard WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
