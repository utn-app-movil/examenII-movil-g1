package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProdDao {
    @Query("SELECT * FROM tbl_product_orders")
    fun getAllFlow(): Flow<List<ProdEntity>>

    @Query("SELECT * FROM tbl_product_orders WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): ProdEntity?

    @Upsert
    suspend fun upsert(entity: ProdEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ProdEntity>)

    @Query("DELETE FROM tbl_product_orders WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)
}
