package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LicDao {
    @Query("SELECT * FROM tbl_licenses")
    fun getAllFlow(): Flow<List<LicEntity>>

    @Query("SELECT * FROM tbl_licenses WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): LicEntity?

    @Upsert
    suspend fun upsert(entity: LicEntity)

    @Upsert
    suspend fun upsertAll(entities: List<LicEntity>)

    @Query("DELETE FROM tbl_licenses WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
