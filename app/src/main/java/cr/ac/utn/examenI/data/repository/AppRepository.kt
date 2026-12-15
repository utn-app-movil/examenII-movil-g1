package cr.ac.utn.examenI.data.repository

import androidx.room.withTransaction
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.remote.AppApiService
import cr.ac.utn.examenI.data.remote.toRecord
import cr.ac.utn.examenI.domain.model.AppModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import retrofit2.HttpException
import java.io.IOException

class AppRepository(private val db: AppDatabase, private val api: AppApiService) : IBaseRepository<AppModel> {
    private val catalog = db.masterCatalogDao()
    private val appointments = MutableStateFlow(emptyList<AppModel>())
    private val specialtyCategory = "APP_SPECIALTY"

    override fun getAllFlow(): StateFlow<List<AppModel>> = appointments

    override suspend fun getById(id: String): AppModel? {
        val response = api.getById(id)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body()?.data?.toModel()
    }

    override suspend fun syncList() {
        val response = api.getAll()
        if (!response.isSuccessful) throw HttpException(response)
        val list = response.body()?.data ?: throw IOException()
        appointments.value = list.map { it.toModel() }
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            if (!response.isSuccessful) throw HttpException(response)
            val data = response.body()?.data ?: throw IOException()
            val specialties = data.specialties ?: throw IOException()
            val doctors = data.doctors ?: throw IOException()
            db.withTransaction {
                for (specialty in catalog.getByCategory(specialtyCategory)) {
                    catalog.clearCategory("APP_DOCTOR_" + specialty.description)
                }
                catalog.clearCategory(specialtyCategory)
                catalog.upsertAll(specialties.map {
                    MasterCatalogEntity("APP_SPECIALTY_" + it.id, specialtyCategory, it.name)
                })
                catalog.upsertAll(doctors.map {
                    MasterCatalogEntity("APP_DOCTOR_" + it.id, "APP_DOCTOR_" + it.specialty, it.name)
                })
            }
        } catch (e: IOException) {
            if (catalog.getByCategory(specialtyCategory).isEmpty()) throw e
        }
        return catalog.getByCategory(specialtyCategory).map { it.description }
    }

    suspend fun getDoctors(specialty: String): List<String> =
        catalog.getByCategory("APP_DOCTOR_" + specialty).map { it.description }

    override suspend fun save(item: AppModel, isNew: Boolean): Boolean {
        val session = db.userSessionDao().getSession() ?: return false
        val body = item.toRecord(session.userId)
        val response = if (isNew) api.create(body) else api.update(item.recordId, body)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body()?.data != null
    }

    override suspend fun delete(id: String): Boolean {
        val response = api.delete(id)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body()?.data != null
    }
}
