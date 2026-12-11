package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NotifDao {
    @Query("SELECT * FROM tbl_notifications")
    fun getAllFlow(): Flow<List<NotifEntity>>

    @Query("SELECT * FROM tbl_notifications WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): NotifEntity?

    @Upsert
    suspend fun upsert(entity: NotifEntity)

    @Upsert
    suspend fun upsertAll(entities: List<NotifEntity>)

    @Query("DELETE FROM tbl_notifications WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
