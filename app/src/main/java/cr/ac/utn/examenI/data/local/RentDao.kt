package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RentDao {
    @Query("SELECT * FROM tbl_rentals")
    fun getAllFlow(): Flow<List<RentEntity>>

    @Query("SELECT * FROM tbl_rentals WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): RentEntity?

    @Upsert
    suspend fun upsert(entity: RentEntity)

    @Upsert
    suspend fun upsertAll(entities: List<RentEntity>)

    @Query("DELETE FROM tbl_rentals WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
