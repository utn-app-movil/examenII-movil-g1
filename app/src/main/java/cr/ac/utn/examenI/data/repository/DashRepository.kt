package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class DashRepository(private val dao: DashDao, private val catalogDao: MasterCatalogDao, private val api: DashApiService) : IBaseRepository<DashEntity> {
    override fun getAllFlow(): Flow<List<DashEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): DashEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val types = data.contributionTypes?.map { it.name } ?: emptyList()
                val years = data.fiscalYears ?: emptyList()

                catalogDao.clearCategory("DASH_CATALOG")
                catalogDao.clearCategory("DASH_FISCAL_YEAR")
                catalogDao.upsertAll(types.map {
                    MasterCatalogEntity(code = it, category = "DASH_CATALOG", description = it)
                })
                catalogDao.upsertAll(years.map {
                    MasterCatalogEntity(
                        code = "FY_${it.year}",
                        category = "DASH_FISCAL_YEAR",
                        description = it.year.toString(),
                        numericValue = if (it.active) 1.0 else 0.0
                    )
                })
                return types
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getByCategory("DASH_CATALOG").map { it.code }
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                val remoteItems = response.body()!!.data!!
                for (item in remoteItems) {
                    if (dao.getById(item.recordId) == null && dao.getById(item.id) == null) {
                        dao.upsert(item)
                    }
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: DashEntity, isNew: Boolean): Boolean {
        try {
            val res = if (isNew) api.create(item) else api.update(item.recordId, item)
            val updated = res.body()?.data ?: item
            dao.upsert(updated)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            dao.upsert(item)
            return true
        }
    }
    override suspend fun delete(id: String): Boolean {
        try { api.delete(id) } catch (e: Exception) { e.printStackTrace() }
        dao.deleteById(id)
        return true
    }
}
