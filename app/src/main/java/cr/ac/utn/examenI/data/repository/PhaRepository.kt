package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import retrofit2.Response

class PhaRepository(private val dao: PhaDao, private val catalogDao: MasterCatalogDao, private val api: PhaApiService) : IBaseRepository<PhaEntity> {
    var lastError: String? = null
        private set

    override fun getAllFlow(): Flow<List<PhaEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): PhaEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val types = response.body()?.data?.medicationTypes ?: emptyList()
            if (response.isSuccessful && types.isNotEmpty()) {
                catalogDao.clearCategory("PHA_CATALOG")
                catalogDao.upsertAll(types.map {
                    MasterCatalogEntity(code = "PHA_" + it.id, category = "PHA_CATALOG", description = it.name)
                })
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getByCategory("PHA_CATALOG").map { it.description }
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            val list = response.body()?.data
            if (response.isSuccessful && list != null) {
                dao.deleteAll()
                dao.upsertAll(list)
            }
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: PhaEntity, isNew: Boolean): Boolean {
        lastError = null
        return try {
            val response = if (isNew) api.create(item) else api.update(item.recordId, item)
            if (response.isSuccessful) {
                val saved = response.body()?.data
                if (saved != null) dao.upsert(saved)
                true
            } else {
                lastError = getErrorMessage(response)
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastError = e.message
            false
        }
    }
    override suspend fun delete(id: String): Boolean {
        lastError = null
        return try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                dao.deleteById(id)
                true
            } else {
                lastError = getErrorMessage(response)
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastError = e.message
            false
        }
    }

    private fun getErrorMessage(response: Response<*>): String {
        val body = response.errorBody()?.string()
        if (body.isNullOrEmpty()) return "Error ${response.code()}"
        return try {
            JSONObject(body).optString("message", "Error ${response.code()}")
        } catch (e: Exception) {
            "Error ${response.code()}"
        }
    }
}
