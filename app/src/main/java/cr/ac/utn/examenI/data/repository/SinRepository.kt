package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class SinRepository(private val dao: SinDao, private val catalogDao: MasterCatalogDao, private val api: SinApiService) : IBaseRepository<SinEntity> {
    override fun getAllFlow(): Flow<List<SinEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): SinEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalogDto = response.body()?.data
            if (catalogDto != null) {
                val bankDtos = catalogDto.banks ?: emptyList()
                val limitDtos = catalogDto.limits ?: emptyList()

                val bankEntities = bankDtos.map { BankEntity(code = it.code, name = it.name) }
                val limitEntities = limitDtos.map { SinpeLimitEntity(code = it.code, description = it.description, amount = it.amount) }

                if (bankEntities.isNotEmpty()) dao.upsertBanks(bankEntities)
                if (limitEntities.isNotEmpty()) dao.upsertLimits(limitEntities)

                val bankNames = bankEntities.map { it.name }
                if (bankNames.isNotEmpty()) return bankNames
            }
        } catch (e: Exception) { e.printStackTrace() }

        val localBanks = dao.getBanks()
        if (localBanks.isNotEmpty()) {
            return localBanks.map { it.name }
        }
        return catalogDao.getByCategory("SIN_CATALOG").map { it.code }
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: SinEntity, isNew: Boolean): Boolean {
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
