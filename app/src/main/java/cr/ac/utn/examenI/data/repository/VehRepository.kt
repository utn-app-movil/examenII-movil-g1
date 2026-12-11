package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class VehRepository(private val dao: VehDao, private val catalogDao: MasterCatalogDao, private val api: VehApiService) : IBaseRepository<VehEntity> {
    override fun getAllFlow(): Flow<List<VehEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): VehEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val list = response.body()?.data?.brands?.map { it.name } ?: emptyList()
            if (list.isNotEmpty()) {
                catalogDao.upsertAll(list.map { MasterCatalogEntity(code = it, category = "VEH_CATALOG", description = it) })
                return list
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getByCategory("VEH_CATALOG").map { it.code }
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: VehEntity, isNew: Boolean): Boolean {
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
