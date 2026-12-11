package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainDao {
    @Query("SELECT * FROM tbl_training")
    fun getAllFlow(): Flow<List<TrainEntity>>

    @Query("SELECT * FROM tbl_training WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): TrainEntity?

    @Upsert
    suspend fun upsert(entity: TrainEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TrainEntity>)

    @Query("DELETE FROM tbl_training WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
