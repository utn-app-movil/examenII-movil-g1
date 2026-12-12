package cr.ac.utn.examenI.data.repository

import android.util.Log
import com.google.gson.JsonParser
import cr.ac.utn.examenI.data.local.FliDao
import cr.ac.utn.examenI.data.local.FliEntity
import cr.ac.utn.examenI.data.local.MasterCatalogDao
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.FliApiService
import cr.ac.utn.examenI.data.remote.dto.FliDto
import kotlinx.coroutines.flow.Flow

class FliRepository(
    private val dao: FliDao,
    private val catalogDao: MasterCatalogDao,
    private val api: FliApiService
) : IBaseRepository<FliEntity> {

    var lastErrorMessage: String? = null

    override fun getAllFlow(): Flow<List<FliEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): FliEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            if (response.isSuccessful && response.body()?.data != null) {
                val catalogDto = response.body()!!.data!!
                val airportList = catalogDto.airports?.map { it.name } ?: emptyList()
                val airlineList = catalogDto.airlines?.map { it.name } ?: emptyList()

                if (airportList.isNotEmpty()) {
                    catalogDao.upsertAll(airportList.map {
                        MasterCatalogEntity(code = it, category = "FLI_AIRPORTS", description = it)
                    })
                }
                if (airlineList.isNotEmpty()) {
                    catalogDao.upsertAll(airlineList.map {
                        MasterCatalogEntity(code = it, category = "FLI_AIRLINES", description = it)
                    })
                }
                return airportList
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getByCategory("FLI_AIRPORTS").map { it.code }
    }

    suspend fun fetchAirlinesCatalog(): List<String> {
        return catalogDao.getByCategory("FLI_AIRLINES").map { it.code }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                val dtoList = response.body()!!.data!!
                dao.upsertAll(dtoList.map { it.toEntity() })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun saveDto(dto: FliDto, isNew: Boolean): Boolean {
        lastErrorMessage = null
        try {
            val response = if (isNew) {
                api.create(dto)
            } else {
                val recordId = dto.recordId.takeIf { !it.isNullOrEmpty() } ?: dto.id
                api.update(recordId, dto)
            }
            if (response.isSuccessful && response.body()?.data != null) {
                val serverDto = response.body()!!.data!!
                dao.upsert(serverDto.toEntity())
                return true
            } else {
                val errorString = response.errorBody()?.string()
                Log.e("FliRepository", "HTTP ${response.code()}: $errorString")
                lastErrorMessage = extractServerMessage(errorString) ?: "Error ${response.code()} al guardar en el servidor"
                return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastErrorMessage = e.localizedMessage ?: "Error de red"
            return false
        }
    }

    override suspend fun save(item: FliEntity, isNew: Boolean): Boolean {
        return saveDto(item.toDto(), isNew)
    }

    override suspend fun delete(id: String): Boolean {
        lastErrorMessage = null
        try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                dao.deleteById(id)
                return true
            } else {
                val errorString = response.errorBody()?.string()
                Log.e("FliRepository", "Delete HTTP ${response.code()}: $errorString")
                lastErrorMessage = extractServerMessage(errorString) ?: "Error ${response.code()} al eliminar del servidor"
                return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastErrorMessage = e.localizedMessage ?: "Error de red"
            return false
        }
    }

    private fun extractServerMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            val jsonObj = JsonParser.parseString(errorJson).asJsonObject
            if (jsonObj.has("message")) jsonObj.get("message").asString
            else errorJson
        } catch (e: Exception) {
            errorJson
        }
    }
}
