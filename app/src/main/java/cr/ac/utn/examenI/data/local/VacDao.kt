package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VacDao {
    @Query("SELECT * FROM tbl_vaccines")
    fun getAllFlow(): Flow<List<VacEntity>>

    @Query("SELECT * FROM tbl_vaccines WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): VacEntity?

    @Upsert
    suspend fun upsert(entity: VacEntity)

    @Upsert
    suspend fun upsertAll(entities: List<VacEntity>)

    @Query("DELETE FROM tbl_vaccines WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
