package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface EnsDao {
    @Query("SELECT * FROM tbl_insurance_policies")
    fun getAllFlow(): Flow<List<EnsEntity>>

    @Query("SELECT * FROM tbl_insurance_policies WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): EnsEntity?

    @Upsert
    suspend fun upsert(entity: EnsEntity)

    @Upsert
    suspend fun upsertAll(entities: List<EnsEntity>)

    @Query("DELETE FROM tbl_insurance_policies WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
