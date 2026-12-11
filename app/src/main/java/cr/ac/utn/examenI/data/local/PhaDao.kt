package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PhaDao {
    @Query("SELECT * FROM tbl_pharmacy_sales")
    fun getAllFlow(): Flow<List<PhaEntity>>

    @Query("SELECT * FROM tbl_pharmacy_sales WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): PhaEntity?

    @Upsert
    suspend fun upsert(entity: PhaEntity)

    @Upsert
    suspend fun upsertAll(entities: List<PhaEntity>)

    @Query("DELETE FROM tbl_pharmacy_sales WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
