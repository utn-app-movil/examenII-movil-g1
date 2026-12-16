package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.InvDao
import cr.ac.utn.examenI.data.local.InvEntity
import cr.ac.utn.examenI.data.local.MasterCatalogDao
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.remote.InvApiService
import kotlinx.coroutines.flow.Flow

class InvRepository(
    private val dao: InvDao,
    private val catalogDao: MasterCatalogDao,
    private val api: InvApiService
) : IBaseRepository<InvEntity> {

    companion object {
        private const val CATALOG_CATEGORY = "INV_CATALOG"
    }

    override fun getAllFlow(): Flow<List<InvEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): InvEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val suppliers = response.body()?.data?.suppliers.orEmpty()
            if (response.isSuccessful && suppliers.isNotEmpty()) {
                catalogDao.clearCategory(CATALOG_CATEGORY)
                catalogDao.upsertAll(
                    suppliers.map {

                        MasterCatalogEntity(
                            code = "${CATALOG_CATEGORY}_${it.id.ifEmpty { it.name }}",
                            category = CATALOG_CATEGORY,
                            description = it.name
                        )
                    }
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getByCategory(CATALOG_CATEGORY).map { it.description }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                val normalized = items.map { it.copy(recordId = it.key()) }
                dao.deleteNotIn(normalized.map { it.recordId })
                dao.upsertAll(normalized)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: InvEntity, isNew: Boolean): Boolean {
        return try {
            val response = if (isNew) api.create(item) else api.update(item.recordId, item)
            if (!response.isSuccessful) {
                android.util.Log.e(
                    "InvRepository",
                    "Save failed: HTTP ${response.code()} - ${response.errorBody()?.string()}"
                )
            }
            response.isSuccessful
        } catch (e: Exception) {
            android.util.Log.e("InvRepository", "Save exception", e)
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                dao.deleteById(id)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun isProductCodeTaken(productCode: String, excludeRecordId: String?): Boolean {
        return try {
            val response = api.getAll()
            val items = response.body()?.data.orEmpty()
            response.isSuccessful && items.any {
                it.productCode.equals(productCode, ignoreCase = true) &&
                        (excludeRecordId.isNullOrEmpty() || it.key() != excludeRecordId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun InvEntity.key(): String {
        val rid: String? = recordId
        return if (rid.isNullOrEmpty()) id else rid
    }
}