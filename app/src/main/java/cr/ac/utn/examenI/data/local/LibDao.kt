package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LibDao {
    @Query("SELECT * FROM tbl_books")
    fun getAllFlow(): Flow<List<LibEntity>>

    @Query("SELECT * FROM tbl_books WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): LibEntity?

    @Upsert
    suspend fun upsert(entity: LibEntity)

    @Upsert
    suspend fun upsertAll(entities: List<LibEntity>)

    @Query("DELETE FROM tbl_books WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
