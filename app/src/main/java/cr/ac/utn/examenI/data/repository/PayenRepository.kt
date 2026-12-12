package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class PayenRepository(private val dao: PayenDao, private val catalogDao: MasterCatalogDao, private val api: PayenApiService) : IBaseRepository<PayenEntity> {

    companion object {
        const val CATEGORY_INSURER = "PAYEN_INSURER"
        const val CATEGORY_MIN_COVERAGE = "PAYEN_MIN_COVERAGE"
        const val CATEGORY_MIN_PREMIUM = "PAYEN_MIN_PREMIUM"
    }

    override fun getAllFlow(): Flow<List<PayenEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): PayenEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalog = response.body()?.data
            val insurers = catalog?.insurers.orEmpty()
            if (response.isSuccessful && insurers.isNotEmpty()) {
                val items = mutableListOf<MasterCatalogEntity>()
                insurers.forEach {
                    items.add(MasterCatalogEntity(code = "${CATEGORY_INSURER}_${it.code}", category = CATEGORY_INSURER, description = it.name))
                }
                catalog?.baseCoverages.orEmpty().forEach {
                    items.add(MasterCatalogEntity(code = "${CATEGORY_MIN_COVERAGE}_${it.insurer}", category = CATEGORY_MIN_COVERAGE, description = it.insurer, numericValue = it.minCoverage))
                    items.add(MasterCatalogEntity(code = "${CATEGORY_MIN_PREMIUM}_${it.insurer}", category = CATEGORY_MIN_PREMIUM, description = it.insurer, numericValue = it.minPremium))
                }
                catalogDao.upsertAll(items)
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getByCategory(CATEGORY_INSURER).map { it.code.removePrefix("${CATEGORY_INSURER}_") }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }

    override suspend fun save(item: PayenEntity, isNew: Boolean): Boolean {
        val res = if (isNew) api.create(item.toRequest()) else api.update(item.recordId, item.toRequest())
        if (!res.isSuccessful) {
            val body = res.errorBody()?.string().orEmpty()
            throw IllegalStateException(body.ifBlank { "HTTP ${res.code()}" })
        }
        dao.upsert(res.body()?.data ?: item)
        return true
    }

    override suspend fun delete(id: String): Boolean {
        val res = api.delete(id)
        if (!res.isSuccessful) {
            val body = res.errorBody()?.string().orEmpty()
            throw IllegalStateException(body.ifBlank { "HTTP ${res.code()}" })
        }
        dao.deleteById(id)
        return true
    }
}