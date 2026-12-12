package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import cr.ac.utn.examenI.domain.model.ExchModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class ExchRepository(
    private val dao: ExchDao,
    private val exchCatalogDao: ExchCatalogDao?,
    private val api: ExchApiService
) : IBaseRepository<ExchEntity> {

    constructor(dao: ExchDao, masterCatalogDao: MasterCatalogDao, api: ExchApiService) : this(
        dao,
        null as ExchCatalogDao?,
        api
    )

    override fun getAllFlow(): Flow<List<ExchEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): ExchEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        syncCatalog()
        return exchCatalogDao?.getAllCurrencies()?.map { it.code } ?: emptyList()
    }

    suspend fun syncCatalog() {
        if (exchCatalogDao == null) return
        try {
            val response = api.getCatalog()
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                dto.exchangeRates?.let { list ->
                    exchCatalogDao.upsertRates(list.map { ExchRateEntity(it.code, it.name, it.rate) })
                }
                dto.currencies?.let { list ->
                    exchCatalogDao.upsertCurrencies(list.map { ExchCurrencyEntity(it.code, it.name, it.symbol, it.dailyLimit) })
                }
                dto.banks?.let { list ->
                    exchCatalogDao.upsertBanks(list.map { ExchBankEntity(it.code, it.name) })
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            val ratesRes = api.getRates()
            if (ratesRes.isSuccessful && ratesRes.body()?.data != null) {
                val list = ratesRes.body()!!.data!!
                exchCatalogDao.upsertRates(list.map { ExchRateEntity(it.code, it.name, it.rate) })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun fetchExchangesFromApi(): List<ExchModel> {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                return response.body()!!.data!!.map { it.toDomain() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return emptyList()
    }

    fun getCurrenciesFlow(): Flow<List<ExchCurrencyEntity>> = exchCatalogDao?.getAllCurrenciesFlow() ?: emptyFlow()
    fun getBanksFlow(): Flow<List<ExchBankEntity>> = exchCatalogDao?.getAllBanksFlow() ?: emptyFlow()
    fun getRatesFlow(): Flow<List<ExchRateEntity>> = exchCatalogDao?.getAllRatesFlow() ?: emptyFlow()
    suspend fun getRateByCode(code: String): ExchRateEntity? = exchCatalogDao?.getRateByCode(code)

    override suspend fun syncList() {
        fetchExchangesFromApi()
    }

    suspend fun saveWithDetails(item: ExchEntity, isNew: Boolean): Pair<Boolean, String> {
        return try {
            val idToUse = if (!item.recordId.isNullOrEmpty()) item.recordId else item.id
            val res = if (isNew) api.create(item) else api.update(idToUse, item)
            if (res.isSuccessful) {
                Pair(true, "OK")
            } else {
                val err = res.errorBody()?.string() ?: res.message()
                Pair(false, "HTTP ${res.code()}: $err")
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Error de red")
        }
    }

    suspend fun deleteWithDetails(id: String, altId: String = ""): Pair<Boolean, String> {
        return try {
            val res = api.delete(id)
            if (res.isSuccessful) {
                Pair(true, "OK")
            } else if (res.code() == 404 && altId.isNotEmpty() && altId != id) {
                val altRes = api.delete(altId)
                if (altRes.isSuccessful) {
                    Pair(true, "OK")
                } else {
                    val err = altRes.errorBody()?.string() ?: altRes.message()
                    Pair(false, "HTTP ${altRes.code()}: $err")
                }
            } else {
                val err = res.errorBody()?.string() ?: res.message()
                Pair(false, "HTTP ${res.code()}: $err")
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Error de red")
        }
    }

    override suspend fun save(item: ExchEntity, isNew: Boolean): Boolean {
        return saveWithDetails(item, isNew).first
    }

    override suspend fun delete(id: String): Boolean {
        return deleteWithDetails(id).first
    }
}
