package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PriorityDao {
    @Query("SELECT * FROM tbl_prioridades")
    fun getAllFlow(): Flow<List<PriorityEntity>>

    @Query("SELECT * FROM tbl_prioridades")
    suspend fun getAll(): List<PriorityEntity>

    @Upsert
    suspend fun upsertAll(entities: List<PriorityEntity>)
}
