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

    suspend fun fetchRecord(recordId: String): MedRecordDto {
        val response = api.getRecord(recordId)
        if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code()}")
        return response.body()?.data ?: throw IllegalStateException("Record not found")
    }

    suspend fun savedMedications(): List<String> = catalogDao.getByCategory("MED_CATALOG").map { it.description }.distinct()

    suspend fun saveRecord(request: MedRecordRequest, recordId: String?) {
        val response = if (recordId.isNullOrBlank()) api.createRecord(request) else api.updateRecord(recordId, request)
        if (!response.isSuccessful) {
            val message = try {
                com.google.gson.JsonParser.parseString(response.errorBody()?.string().orEmpty())
                    .asJsonObject.get("message")?.asString
            } catch (_: Exception) { null }
            throw IllegalStateException(message ?: "HTTP ${response.code()}")
        }
        if (!recordId.isNullOrBlank()) {
            val stored = fetchRecord(recordId)
            if (stored.name != request.name || stored.firstName != request.firstName ||
                stored.lastName != request.lastName || stored.dateTime != request.dateTime ||
                stored.bloodPressure != request.bloodPressure || stored.weight != request.weight ||
                stored.height != request.height || stored.oxygen != request.oxygen ||
                stored.medications != request.medications) {
                throw IllegalStateException("La API respondió éxito, pero el registro no conservó los cambios")
            }
        }
    }

    suspend fun deleteRecord(recordId: String) {
        val response = api.deleteRecord(recordId)
        if (!response.isSuccessful) {
            val message = try {
                com.google.gson.JsonParser.parseString(response.errorBody()?.string().orEmpty())
                    .asJsonObject.get("message")?.asString
            } catch (_: Exception) { null }
            throw IllegalStateException(message ?: "HTTP ${response.code()}")
        }
        val check = api.getRecord(recordId)
        if (check.isSuccessful) throw IllegalStateException("La API respondió éxito, pero el registro sigue disponible")
        if (check.code() != 404) throw IllegalStateException("No se pudo confirmar el borrado: HTTP ${check.code()}")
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
