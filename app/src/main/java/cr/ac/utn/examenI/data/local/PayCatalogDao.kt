package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface PayCatalogDao {
    @Upsert
    suspend fun upsertPositions(items: List<PayPositionEntity>)

    @Upsert
    suspend fun upsertDeductions(items: List<PayDeductionEntity>)

    @Upsert
    suspend fun upsertRates(items: List<CurrencyRateEntity>)

    @Query("SELECT * FROM tbl_puestos ORDER BY id")
    suspend fun getPositions(): List<PayPositionEntity>

    @Query("SELECT * FROM tbl_porcentajes_ley ORDER BY code")
    suspend fun getDeductions(): List<PayDeductionEntity>

    @Query("SELECT * FROM tbl_tasas_cambio ORDER BY code")
    suspend fun getRates(): List<CurrencyRateEntity>
}
