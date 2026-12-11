package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MasterCatalogDao {
    @Query("SELECT * FROM master_catalogs WHERE category = :category")
    fun getByCategoryFlow(category: String): Flow<List<MasterCatalogEntity>>

    @Query("SELECT * FROM master_catalogs WHERE category = :category")
    suspend fun getByCategory(category: String): List<MasterCatalogEntity>

    @Upsert
    suspend fun upsertAll(items: List<MasterCatalogEntity>)

    @Query("DELETE FROM master_catalogs WHERE category = :category")
    suspend fun clearCategory(category: String)
}
