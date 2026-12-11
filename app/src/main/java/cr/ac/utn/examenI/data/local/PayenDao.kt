package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PayenDao {
    @Query("SELECT * FROM tbl_policy_payments")
    fun getAllFlow(): Flow<List<PayenEntity>>

    @Query("SELECT * FROM tbl_policy_payments WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): PayenEntity?

    @Upsert
    suspend fun upsert(entity: PayenEntity)

    @Upsert
    suspend fun upsertAll(entities: List<PayenEntity>)

    @Query("DELETE FROM tbl_policy_payments WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
