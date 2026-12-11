package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FliDao {
    @Query("SELECT * FROM tbl_flights")
    fun getAllFlow(): Flow<List<FliEntity>>

    @Query("SELECT * FROM tbl_flights WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): FliEntity?

    @Upsert
    suspend fun upsert(entity: FliEntity)

    @Upsert
    suspend fun upsertAll(entities: List<FliEntity>)

    @Query("DELETE FROM tbl_flights WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
