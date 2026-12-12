package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class MedRepository(private val dao: MedDao, private val catalogDao: MasterCatalogDao, private val api: MedApiService) : IBaseRepository<MedEntity> {
    suspend fun fetchRecords(): List<MedRecordDto> {
        val response = api.getRecords()
        if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code()}")
        return response.body()?.data.orEmpty()
    }

    override fun getAllFlow(): Flow<List<MedEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): MedEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val list = response.body()?.data?.drugs.orEmpty()
            if (list.isNotEmpty()) {
                catalogDao.upsertAll(list.map { MasterCatalogEntity(code = it.id, category = "MED_CATALOG", description = it.name) })
                return list.map { it.name }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getByCategory("MED_CATALOG").map { it.description }
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: MedEntity, isNew: Boolean): Boolean {
        try {
            val res = if (isNew) api.create(item) else api.update(item.recordId, item)
            val updated = res.body()?.data ?: item
            dao.upsert(updated)
            return true
        } catch (e: Exception) { e.printStackTrace(); dao.upsert(item); return true }
    }
    override suspend fun delete(id: String): Boolean {
        try { api.delete(id) } catch (e: Exception) { e.printStackTrace() }
        dao.deleteById(id)
        return true
    }
}
