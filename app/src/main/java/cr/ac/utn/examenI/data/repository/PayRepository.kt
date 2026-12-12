package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Response

class PayRepository(private val dao: PayDao, private val catalogDao: PayCatalogDao, private val api: PayApiService) : IBaseRepository<PayEntity> {
    // Keep the original constructor for RepositoryFactory. README: payroll records are remote-only.
    private val records = MutableStateFlow<List<PayEntity>>(emptyList())
    var lastMessage: String = ""
        private set

    override fun getAllFlow(): Flow<List<PayEntity>> = records

    private fun <T> checked(response: Response<ApiResponse<T>>, expected: String): T? {
        val body = response.body()
        if (response.isSuccessful && body?.responseCode == expected && body.data != null) {
            lastMessage = body.message.orEmpty()
            return body.data
        }
        lastMessage = if (response.isSuccessful) body?.message.orEmpty() else {
            val raw = response.errorBody()?.string()
            runCatching { JsonParser.parseString(raw ?: "{}").asJsonObject.get("message")?.asString }.getOrNull().orEmpty()
        }
        if (lastMessage.isBlank()) lastMessage = "HTTP ${response.code()}"
        return null
    }

    private fun fail(error: Exception) {
        if (error is CancellationException) throw error
        lastMessage = error.localizedMessage ?: "Error de comunicación."
    }

    override suspend fun getById(id: String): PayEntity? = try {
        checked(api.getById(id), "RECORD_FOUND")?.toEntity()
    } catch (e: Exception) { fail(e); null }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val catalog = checked(api.getCatalog(), "CATALOG_FOUND")
            if (catalog != null) {
                catalogDao.upsertPositions(catalog.positions.orEmpty().map {
                    PayPositionEntity(it.id, it.name, it.overtimeRate)
                })
                catalogDao.upsertDeductions(catalog.legalDeductions.orEmpty().map {
                    PayDeductionEntity(it.code, it.name, it.percentage, it.active)
                })
            }
        } catch (e: Exception) { fail(e) }
        // README section 2.1: synchronize rates independently; no conversion field is required.
        try {
            val response = api.getCurrencyRates()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val rates = if (data.isJsonArray) data.asJsonArray else if (data.isJsonObject) {
                    val obj = data.asJsonObject
                    listOf("rates", "exchangeRates", "currencies").firstNotNullOfOrNull { key ->
                        obj.get(key)?.takeIf { it.isJsonArray }?.asJsonArray
                    }
                } else null
                if (rates != null) {
                    catalogDao.upsertRates(rates.mapNotNull { value ->
                        runCatching {
                            val row = value.asJsonObject
                            CurrencyRateEntity(row.get("code").asString, row.get("name").asString, row.get("rate").asDouble)
                        }.getOrNull()
                    })
                }
            }
        } catch (e: Exception) { if (e is CancellationException) throw e }
        return catalogDao.getPositions().map { it.name }
    }

    // Keep the existing UI contract; the values are now read from the typed Room tables.
    suspend fun positions() = catalogDao.getPositions().map {
        MasterCatalogEntity(it.id, "PAY_POSITIONS", it.name, it.overtimeRate)
    }
    suspend fun deductions() = catalogDao.getDeductions().map {
        MasterCatalogEntity(it.code, "PAY_DEDUCTIONS", it.name, if (it.active) it.percentage else 0.0)
    }

    override suspend fun syncList() {
        try {
            val data = checked(api.getAll(), "RECORDS_FOUND")
            if (data != null) records.value = data.map { it.toEntity() }
        } catch (e: Exception) { fail(e) }
    }

    override suspend fun save(item: PayEntity, isNew: Boolean): Boolean = try {
        val request = item.toRequest()
        val response = if (isNew) api.create(request) else api.update(item.recordId, request)
        val saved = checked(response, if (isNew) "RECORD_CREATED" else "RECORD_UPDATED")?.toEntity()
        if (saved != null) {
            records.value = records.value.filterNot { it.recordId == saved.recordId } + saved
            true
        } else false
    } catch (e: Exception) { fail(e); false }

    override suspend fun delete(id: String): Boolean = try {
        val deleted = checked(api.delete(id), "RECORD_DELETED")
        if (deleted != null) {
            records.value = records.value.filterNot { it.recordId == id }
            true
        } else false
    } catch (e: Exception) { fail(e); false }
}
