package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PayDao {
    @Query("SELECT * FROM tbl_payroll")
    fun getAllFlow(): Flow<List<PayEntity>>

    @Query("SELECT * FROM tbl_payroll WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): PayEntity?

    @Upsert
    suspend fun upsert(entity: PayEntity)

    @Upsert
    suspend fun upsertAll(entities: List<PayEntity>)

    @Query("DELETE FROM tbl_payroll WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
