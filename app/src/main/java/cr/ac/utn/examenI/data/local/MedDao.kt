package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MedDao {
    @Query("SELECT * FROM tbl_medications")
    fun getAllFlow(): Flow<List<MedEntity>>

    @Query("SELECT * FROM tbl_medications WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): MedEntity?

    @Upsert
    suspend fun upsert(entity: MedEntity)

    @Upsert
    suspend fun upsertAll(entities: List<MedEntity>)

    @Query("DELETE FROM tbl_medications WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
