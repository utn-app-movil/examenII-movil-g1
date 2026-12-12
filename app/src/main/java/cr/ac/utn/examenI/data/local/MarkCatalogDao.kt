package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface MarkCatalogDao {
    @Query("SELECT * FROM tbl_canales_difusion ORDER BY name ASC")
    suspend fun getChannels(): List<MarkChannelEntity>

    @Query("SELECT * FROM tbl_limites_presupuesto")
    suspend fun getBudgetLimits(): List<MarkBudgetLimitEntity>

    @Upsert
    suspend fun upsertChannels(items: List<MarkChannelEntity>)

    @Upsert
    suspend fun upsertBudgetLimits(items: List<MarkBudgetLimitEntity>)
}