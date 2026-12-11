package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ShipDao {
    @Query("SELECT * FROM tbl_shipping")
    fun getAllFlow(): Flow<List<ShipEntity>>

    @Query("SELECT * FROM tbl_shipping WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): ShipEntity?

    @Upsert
    suspend fun upsert(entity: ShipEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ShipEntity>)

    @Query("DELETE FROM tbl_shipping WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
