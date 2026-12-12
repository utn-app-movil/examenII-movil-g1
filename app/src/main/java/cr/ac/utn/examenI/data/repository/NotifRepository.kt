package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class NotifRepository(
    private val dao: NotifDao,
    private val catalogDao: MasterCatalogDao,
    private val api: NotifApiService,
    private val priorityDao: PriorityDao? = null
) : IBaseRepository<NotifEntity> {
    override fun getAllFlow(): Flow<List<NotifEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): NotifEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val prioritiesDto = response.body()?.data?.priorities ?: emptyList()
            if (prioritiesDto.isNotEmpty()) {
                val list = prioritiesDto.map { it.name }
                catalogDao.upsertAll(list.map { MasterCatalogEntity(code = it, category = "NOTIF_CATALOG", description = it) })
                priorityDao?.upsertAll(prioritiesDto.map { PriorityEntity(id = it.id, name = it.name) })
                return list
            }
        } catch (e: Exception) { e.printStackTrace() }
        val prioritiesFromDb = priorityDao?.getAll()?.map { it.name } ?: emptyList()
        if (prioritiesFromDb.isNotEmpty()) return prioritiesFromDb
        return catalogDao.getByCategory("NOTIF_CATALOG").map { it.code }
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: NotifEntity, isNew: Boolean): Boolean {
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
