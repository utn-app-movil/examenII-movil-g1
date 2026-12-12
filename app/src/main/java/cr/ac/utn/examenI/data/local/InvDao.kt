package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface InvDao {
    @Query("SELECT * FROM tbl_inventory")
    fun getAllFlow(): Flow<List<InvEntity>>

    @Query("SELECT * FROM tbl_inventory WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): InvEntity?

    @Upsert
    suspend fun upsert(entity: InvEntity)

    @Upsert
    suspend fun upsertAll(entities: List<InvEntity>)

    @Query("DELETE FROM tbl_inventory WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)

    @Query("DELETE FROM tbl_inventory WHERE recordId NOT IN (:ids)")
    suspend fun deleteNotIn(ids: List<String>)
}
