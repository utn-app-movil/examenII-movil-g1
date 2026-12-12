package cr.ac.utn.examenI.data.repository

import com.google.gson.Gson
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val CATEGORY_BRAND = "VEH_BRAND"
private const val CATEGORY_VEHICLE_TYPE = "VEH_VEHICLE_TYPE"

class VehRepository(private val dao: VehDao, private val catalogDao: MasterCatalogDao, private val api: VehApiService) : IBaseRepository<VehEntity> {

    // The list comes directly from the API; Room is only used for the catalogs.
    private val items = MutableStateFlow<List<VehEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<VehEntity>> = items.asStateFlow()

    override suspend fun getById(id: String): VehEntity? {
        return try {
            val response = api.getById(id)
            if (response.isSuccessful) response.body()?.data else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalog = response.body()?.data
            if (response.isSuccessful && catalog != null) {
                val brands = catalog.brands ?: emptyList()
                val vehicleTypes = catalog.vehicleTypes ?: emptyList()
                catalogDao.upsertAll(brands.map { MasterCatalogEntity(code = "${CATEGORY_BRAND}_${it.id}", category = CATEGORY_BRAND, description = it.name) })
                catalogDao.upsertAll(vehicleTypes.map { MasterCatalogEntity(code = "${CATEGORY_VEHICLE_TYPE}_${it.id}", category = CATEGORY_VEHICLE_TYPE, description = it.name) })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return getBrands()
    }

    suspend fun getBrands(): List<String> = catalogDao.getByCategory(CATEGORY_BRAND).map { it.description }

    suspend fun getVehicleTypes(): List<String> = catalogDao.getByCategory(CATEGORY_VEHICLE_TYPE).map { it.description }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful) items.value = response.body()?.data ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: VehEntity, isNew: Boolean): Boolean = saveRecord(item, isNew).isSuccess

    override suspend fun delete(id: String): Boolean = deleteRecord(id).isSuccess

    suspend fun saveRecord(item: VehEntity, isNew: Boolean): Result<VehEntity> {
        return try {
            val response = if (isNew) api.create(item) else api.update(item.recordId, item)
            val saved = response.body()?.data
            if (response.isSuccessful && saved != null) {
                Result.success(saved)
            } else {
                Result.failure(Exception(getErrorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(id: String): Result<Unit> {
        return try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(getErrorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun getErrorMessage(errorBody: String?): String? {
        return try {
            Gson().fromJson(errorBody, ApiResponse::class.java)?.message
        } catch (e: Exception) {
            null
        }
    }
}
