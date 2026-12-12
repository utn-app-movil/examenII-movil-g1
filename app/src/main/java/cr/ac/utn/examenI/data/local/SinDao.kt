package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SinDao {
    @Query("SELECT * FROM tbl_sinpe")
    fun getAllFlow(): Flow<List<SinEntity>>

    @Query("SELECT * FROM tbl_sinpe WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): SinEntity?

    @Upsert
    suspend fun upsert(entity: SinEntity)

    @Upsert
    suspend fun upsertAll(entities: List<SinEntity>)

    @Query("DELETE FROM tbl_sinpe WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)

    @Upsert
    suspend fun upsertBanks(banks: List<BankEntity>)

    @Query("SELECT * FROM tbl_bancos")
    suspend fun getBanks(): List<BankEntity>

    @Upsert
    suspend fun upsertLimits(limits: List<SinpeLimitEntity>)

    @Query("SELECT * FROM tbl_limites_sinpe")
    suspend fun getLimits(): List<SinpeLimitEntity>
}
