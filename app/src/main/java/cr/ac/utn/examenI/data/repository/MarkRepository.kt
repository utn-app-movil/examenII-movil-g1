package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class MarkRepository(private val dao: MarkDao, private val catalogDao: MarkCatalogDao, private val api: MarkApiService) : IBaseRepository<MarkEntity> {

    private val items = MutableStateFlow<List<MarkEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<MarkEntity>> = items

    override suspend fun getById(id: String): MarkEntity? {
        return try {
            api.getAll().body()?.data?.find { it.recordId == id }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Catalog from API saved in Room (tbl_canales_difusion / tbl_limites_presupuesto)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val data = api.getCatalog().body()?.data
            val channels = data?.channels ?: emptyList()
            if (channels.isNotEmpty()) {
                catalogDao.upsertChannels(channels.map { MarkChannelEntity(id = it.id, name = it.name) })
            }
            val limits = data?.budgetLimits ?: emptyList()
            if (limits.isNotEmpty()) {
                catalogDao.upsertBudgetLimits(limits.map { MarkBudgetLimitEntity(channel = it.channel, maxBudget = it.maxBudget) })
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getChannels().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful) items.value = response.body()?.data ?: emptyList()
        } catch (e: Exception) { e.printStackTrace() }
    }

    override suspend fun save(item: MarkEntity, isNew: Boolean): Boolean {
        return try {
            val res = if (isNew) api.create(item) else api.update(item.recordId, item)
            res.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            api.delete(id).isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}