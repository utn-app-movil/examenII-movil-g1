package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.domain.model.RecruModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import org.json.JSONObject

private const val RECRU_VACANCIES = "RECRU_VACANCIES"
private const val RECRU_DEGREES = "RECRU_DEGREES"

class RecruRepository(
    private val catalogDao: MasterCatalogDao,
    private val sessionDao: UserSessionDao,
    private val api: RecruApiService
) : IBaseRepository<RecruModel> {
    private val items = MutableStateFlow<List<RecruModel>>(emptyList())

    override fun getAllFlow(): Flow<List<RecruModel>> = items

    private suspend fun getSession(): UserSessionEntity {
        val session = sessionDao.getSession() ?: error("No active session.")
        ApiClient.authToken = session.token
        return session
    }

    private fun <T> getData(response: Response<ApiResponse<T>>, expectedCode: String): T {
        val body = response.body()
        if (response.isSuccessful && body != null && body.responseCode == expectedCode && body.data != null) {
            return body.data
        }
        val error = response.errorBody()?.string()
        val message = if (error.isNullOrBlank()) body?.message else
            runCatching { JSONObject(error).optString("message") }.getOrNull()
        throw IllegalStateException(message ?: "API error: HTTP ${response.code()}")
    }

    override suspend fun fetchCatalog(): List<String> {
        getSession()
        val catalog = getData(api.getCatalog(), "CATALOG_FOUND")
        val vacancies = catalog.vacancies.orEmpty()
        val degrees = catalog.academicDegrees.orEmpty()

        // Use the catalog table already provided by the teacher.
        catalogDao.upsertAll(degrees.map {
            MasterCatalogEntity("RECRU_DEGREE_${it.id}", RECRU_DEGREES, it.name, it.level.toDouble())
        })
        catalogDao.upsertAll(vacancies.map { vacancy ->
            val level = degrees.firstOrNull { it.name == vacancy.requiredDegree }?.level
            MasterCatalogEntity("RECRU_VACANCY_${vacancy.id}", RECRU_VACANCIES, vacancy.name, level?.toDouble())
        })
        return getVacancies().map { it.description }
    }

    suspend fun getVacancies() = catalogDao.getByCategory(RECRU_VACANCIES)
    suspend fun getDegrees() = catalogDao.getByCategory(RECRU_DEGREES)

    override suspend fun syncList() {
        getSession()
        items.value = getData(api.getAll(), "RECORDS_FOUND").map { it.toModel() }
    }

    override suspend fun getById(id: String): RecruModel {
        getSession()
        return getData(api.getById(id), "RECORD_FOUND").toModel()
    }

    override suspend fun save(item: RecruModel, isNew: Boolean): Boolean {
        val session = getSession()
        val records = getData(api.getAll(), "RECORDS_FOUND")
        val duplicate = records.any {
            it.id == item.id && it.position.equals(item.positionApplied, true) &&
                (isNew || it.recordId != item.recordId)
        }
        if (duplicate) error("This person has already applied for this vacancy.")

        val request = RecruApplicationInput(
            item.id, item.name, item.firstName, item.lastName, item.phoneNumber,
            item.email, item.address, item.positionApplied, item.degree,
            item.yearsExperience, item.status, session.userId
        )

        if (isNew) getData(api.create(request), "RECORD_CREATED") else getData(api.update(item.recordId, request), "RECORD_UPDATED")
        return true
    }

    override suspend fun delete(id: String): Boolean {
        getSession()
        getData(api.delete(id), "RECORD_DELETED")
        return true
    }

    private fun RecruApplicationDto.toModel() = RecruModel(
        recordId = recordId ?: error("Missing record ID."),
        id = id, name = applicantName, firstName = firstName, lastName = lastName,
        phone = phone.toIntOrNull() ?: 0, phoneNumber = phone, email = email,
        address = address, positionApplied = position, yearsExperience = expYears,
        degree = academicDegree, status = status.orEmpty(),
        interviewDate = createdAt.orEmpty(), createdBy = createdBy.orEmpty()
    )
}
