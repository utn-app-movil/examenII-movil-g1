package cr.ac.utn.examenI.data.repository

import com.google.gson.Gson
import cr.ac.utn.examenI.data.local.CourseEntity
import cr.ac.utn.examenI.data.local.MinimumGradeEntity
import cr.ac.utn.examenI.data.local.TrainCatalogDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.remote.ApiResponse
import cr.ac.utn.examenI.data.remote.TrainApiService
import cr.ac.utn.examenI.data.local.TrainEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Response

class TrainRepository(
    private val catalogDao: TrainCatalogDao,
    private val sessionDao: UserSessionDao,
    private val api: TrainApiService
) : IBaseRepository<TrainEntity> {

    private val items = MutableStateFlow<List<TrainEntity>>(emptyList())

    var lastMessage: String = ""
        private set

    override fun getAllFlow(): Flow<List<TrainEntity>> = items

    override suspend fun getById(id: String): TrainEntity? {
        return try {
            api.getById(id).body()?.data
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
                catalogDao.upsertCourses(
                    catalog.courses.orEmpty().map { CourseEntity(id = it.id, name = it.name, hours = it.hours) }
                )
                catalogDao.upsertMinimumGrades(
                    catalog.minimumGrade.orEmpty().map { MinimumGradeEntity(id = it.id, minGrade = it.minGrade) }
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return getCourses().map { it.name }
    }

    suspend fun getCourses(): List<CourseEntity> = catalogDao.getCourses()

    suspend fun getMinGrade(): Double = catalogDao.getMinimumGrade()?.minGrade ?: 0.0

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful) items.value = response.body()?.data.orEmpty()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: TrainEntity, isNew: Boolean): Boolean {
        return try {
            val userId = sessionDao.getSession()?.userId.orEmpty()
            val itemToSend = item.copy(createdBy = userId)
            val response = if (isNew) api.create(itemToSend)
            else api.update(item.recordId, itemToSend)
            readMessage(response)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            lastMessage = e.message.orEmpty()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val response = api.delete(id)
            readMessage(response)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            lastMessage = e.message.orEmpty()
            false
        }
    }

    private fun readMessage(response: Response<ApiResponse<TrainEntity>>) {
        lastMessage = if (response.isSuccessful) {
            response.body()?.message.orEmpty()
        } else {
            try {
                Gson().fromJson(response.errorBody()?.string(), ApiResponse::class.java)?.message.orEmpty()
            } catch (e: Exception) {
                response.message()
            }
        }
    }
}