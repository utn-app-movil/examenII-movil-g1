package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CliDao {
    @Query("SELECT * FROM tbl_clients")
    fun getAllFlow(): Flow<List<CliEntity>>

    @Query("SELECT * FROM tbl_clients WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): CliEntity?

    @Query("SELECT * FROM tbl_clients WHERE corporateId = :corporateId LIMIT 1")
    suspend fun getByCorporateId(corporateId: String): CliEntity?

    @Upsert
    suspend fun upsert(entity: CliEntity)

    @Upsert
    suspend fun upsertAll(entities: List<CliEntity>)

    @Query("DELETE FROM tbl_clients WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)

    @Query("DELETE FROM tbl_clients")
    suspend fun deleteAll()
}
