package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BidDao {
    @Query("SELECT * FROM tbl_bids")
    fun getAllFlow(): Flow<List<BidEntity>>

    @Query("SELECT * FROM tbl_bids WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): BidEntity?

    @Upsert
    suspend fun upsert(entity: BidEntity)

    @Upsert
    suspend fun upsertAll(entities: List<BidEntity>)

    @Query("DELETE FROM tbl_bids WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
