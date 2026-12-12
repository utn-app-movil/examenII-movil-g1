package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchCatalogDao {
    @Query("SELECT * FROM tbl_tasas_cambio")
    fun getAllRatesFlow(): Flow<List<ExchRateEntity>>

    @Query("SELECT * FROM tbl_tasas_cambio")
    suspend fun getAllRates(): List<ExchRateEntity>

    @Query("SELECT * FROM tbl_tasas_cambio WHERE code = :code LIMIT 1")
    suspend fun getRateByCode(code: String): ExchRateEntity?

    @Upsert
    suspend fun upsertRates(rates: List<ExchRateEntity>)

    @Query("SELECT * FROM tbl_monedas")
    fun getAllCurrenciesFlow(): Flow<List<ExchCurrencyEntity>>

    @Query("SELECT * FROM tbl_monedas")
    suspend fun getAllCurrencies(): List<ExchCurrencyEntity>

    @Upsert
    suspend fun upsertCurrencies(currencies: List<ExchCurrencyEntity>)

    @Query("SELECT * FROM tbl_bancos")
    fun getAllBanksFlow(): Flow<List<ExchBankEntity>>

    @Query("SELECT * FROM tbl_bancos")
    suspend fun getAllBanks(): List<ExchBankEntity>

    @Upsert
    suspend fun upsertBanks(banks: List<ExchBankEntity>)
}
