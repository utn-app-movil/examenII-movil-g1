package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow

private const val LIB_TAG = "LibRepository"
private const val LIB_CATALOG_CATEGORY = "LIB_CATALOG"

class LibRepository(
    private val dao: LibDao,
    private val catalogDao: MasterCatalogDao,
    private val api: LibApiService
) : IBaseRepository<LibEntity> {

    override fun getAllFlow(): Flow<List<LibEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): LibEntity? = dao.getById(id)

    /** GET catalog -> @Upsert in Room -> UI is always populated from Room. */
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val branches = response.body()?.data?.branches.orEmpty()
            if (response.isSuccessful && branches.isNotEmpty()) {
                catalogDao.upsertAll(branches.map {
                    MasterCatalogEntity(
                        code = "LIB_${it.id.ifBlank { it.name }}",
                        category = LIB_CATALOG_CATEGORY,
                        description = it.name,
                        numericValue = it.maxLoanDays.toDouble()
                    )
                })
            } else if (!response.isSuccessful) {
                Log.e(LIB_TAG, "catalog failed: ${response.code()} ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Log.e(LIB_TAG, "catalog error", e)
        }
        return catalogDao.getByCategory(LIB_CATALOG_CATEGORY).map { it.description }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            val remote = response.body()?.data
            if (response.isSuccessful && remote != null) {
                dao.upsertAll(remote.map { it.toEntity() })
            } else {
                Log.e(LIB_TAG, "sync failed: ${response.code()} ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Log.e(LIB_TAG, "sync error", e)
        }
    }

    override suspend fun save(item: LibEntity, isNew: Boolean): Boolean {
        return try {
            val body = item.toDto()
            val response = if (isNew) api.create(body) else api.update(item.recordId, body)
            if (response.isSuccessful) {
                val saved = response.body()?.data?.toEntity()
                if (saved != null) dao.upsert(saved) else syncList()
                true
            } else {
                Log.e(LIB_TAG, "save failed: ${response.code()} ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            Log.e(LIB_TAG, "save error", e)
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val recordId = dao.getById(id)?.recordId ?: id
            val response = api.delete(recordId)
            if (response.isSuccessful) {
                dao.deleteById(recordId)
                true
            } else {
                Log.e(LIB_TAG, "delete failed: ${response.code()} ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            Log.e(LIB_TAG, "delete error", e)
            false
        }
    }
}