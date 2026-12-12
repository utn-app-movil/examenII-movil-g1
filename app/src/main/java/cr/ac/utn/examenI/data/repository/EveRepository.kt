package cr.ac.utn.examenI.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.EveDao
import cr.ac.utn.examenI.data.local.EveEntity
import cr.ac.utn.examenI.data.local.MasterCatalogDao
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.local.TerritoryDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ApiResponse
import cr.ac.utn.examenI.data.remote.EveApiService
import cr.ac.utn.examenI.data.remote.catalog.EveRegistrationRequest
import cr.ac.utn.examenI.data.remote.catalog.EveVenueCatalogItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * Repository coordinating Event Registration REST API operations and Room persistence.
 */
class EveRepository(
    private val dao: EveDao,
    private val catalogDao: MasterCatalogDao,
    private val api: EveApiService,
    private val territoryDao: TerritoryDao? = null,
    private val userSessionDao: UserSessionDao? = null
) : IBaseRepository<EveEntity> {

    private val gson = Gson()

    var lastErrorMessage: String? = null
        private set

    companion object {
        private const val VENUE_CATEGORY = "EVE_VENUE"
        private const val VENUE_CODE_PREFIX = "EVE_VENUE_"
    }

    override fun getAllFlow(): Flow<List<EveEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): EveEntity? = withContext(Dispatchers.IO) {
        dao.getById(id)
    }

    override suspend fun fetchCatalog(): List<String> = withContext(Dispatchers.IO) {
        ensureAuthToken()
        try {
            val response = api.getCatalog()
            val catalog = response.body()?.data
            if (response.isSuccessful && catalog != null) {
                territoryDao?.let { tDao ->
                    val provinces = catalog.provinces.orEmpty()
                        .map { ProvinceEntity(id = it.id, name = it.name) }
                    val cantons = catalog.cantons.orEmpty()
                        .filter { !it.provinceId.isNullOrBlank() }
                        .map { CantonEntity(id = it.id, provinceId = it.provinceId!!, name = it.name) }
                    val districts = catalog.districts.orEmpty()
                        .filter { !it.cantonId.isNullOrBlank() }
                        .map { DistrictEntity(id = it.id, cantonId = it.cantonId!!, name = it.name) }

                    if (provinces.isNotEmpty()) tDao.upsertProvinces(provinces)
                    if (cantons.isNotEmpty()) tDao.upsertCantons(cantons)
                    if (districts.isNotEmpty()) tDao.upsertDistricts(districts)
                }

                val venues = catalog.venues.orEmpty()
                if (venues.isNotEmpty()) {
                    catalogDao.clearCategory(VENUE_CATEGORY)
                    val venueEntities = venues.map { venue ->
                        val item = EveVenueCatalogItem(
                            id = venue.id,
                            name = venue.name,
                            province = venue.province,
                            canton = venue.canton,
                            district = venue.district,
                            capacity = venue.capacity
                        )
                        MasterCatalogEntity(
                            code = "$VENUE_CODE_PREFIX${venue.id}",
                            category = VENUE_CATEGORY,
                            description = gson.toJson(item),
                            numericValue = venue.capacity.toDouble()
                        )
                    }
                    catalogDao.upsertAll(venueEntities)
                    return@withContext venues.map { it.name }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext getVenueCatalog().map { it.name }
    }

    suspend fun getVenueCatalog(): List<EveVenueCatalogItem> = withContext(Dispatchers.IO) {
        catalogDao.getByCategory(VENUE_CATEGORY).mapNotNull { entity ->
            try {
                gson.fromJson(entity.description, EveVenueCatalogItem::class.java)
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun getProvinces(): List<ProvinceEntity> = withContext(Dispatchers.IO) {
        territoryDao?.getAllProvinces() ?: emptyList()
    }

    suspend fun getCantons(provinceId: String): List<CantonEntity> = withContext(Dispatchers.IO) {
        territoryDao?.getCantonsByProvince(provinceId) ?: emptyList()
    }

    suspend fun getDistricts(cantonId: String): List<DistrictEntity> = withContext(Dispatchers.IO) {
        territoryDao?.getDistrictsByCanton(cantonId) ?: emptyList()
    }

    suspend fun findSeatConflict(
        venue: String,
        eventDateTime: String,
        seatNumber: String,
        excludeRecordId: String
    ): EveEntity? = withContext(Dispatchers.IO) {
        dao.findSeatConflict(venue, eventDateTime, seatNumber, excludeRecordId)
    }

    suspend fun findPersonEventConflict(
        personId: String,
        venue: String,
        eventDateTime: String,
        excludeRecordId: String
    ): EveEntity? = withContext(Dispatchers.IO) {
        dao.findPersonEventConflict(personId, venue, eventDateTime, excludeRecordId)
    }

    override suspend fun syncList() = withContext(Dispatchers.IO) {
        ensureAuthToken()
        try {
            val response = api.getAll()
            if (response.isSuccessful) {
                val remoteList = response.body()?.data.orEmpty()
                val venuesByName = getVenueCatalog().associateBy { it.name.lowercase() }
                val entities = remoteList.map { dto ->
                    val venueMeta = venuesByName[dto.venue.orEmpty().lowercase()]
                    dto.toEntity(
                        province = venueMeta?.province.orEmpty(),
                        canton = venueMeta?.canton.orEmpty(),
                        district = venueMeta?.district.orEmpty()
                    )
                }
                dao.replaceAll(entities)
                lastErrorMessage = null
            } else {
                lastErrorMessage = parseErrorMessage(response)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastErrorMessage = e.message
        }
    }

    override suspend fun save(item: EveEntity, isNew: Boolean): Boolean = withContext(Dispatchers.IO) {
        ensureAuthToken()
        lastErrorMessage = null
        try {
            val sessionUserId = userSessionDao?.getSession()?.userId
            val createdBy = sessionUserId?.takeIf { it.isNotBlank() } ?: item.createdBy
            if (createdBy.isBlank()) {
                lastErrorMessage = "Missing active user session."
                return@withContext false
            }

            val formattedPhone = item.phone.toString().padStart(8, '0')
            val request = EveRegistrationRequest(
                id = item.id,
                name = item.name,
                firstName = item.firstName,
                lastName = item.lastName,
                phone = formattedPhone,
                email = item.email,
                address = item.address,
                institution = item.institution,
                venue = item.venue,
                seatNum = item.seatNumber,
                eventType = item.eventType,
                dateTime = item.eventDateTime,
                createdBy = createdBy
            )

            val response = if (isNew) {
                api.create(request)
            } else {
                val targetRecordId = item.recordId.ifBlank { item.id }
                api.update(targetRecordId, request)
            }

            if (response.isSuccessful) {
                val savedDto = response.body()?.data
                val savedEntity = savedDto?.toEntity(
                    province = item.province,
                    canton = item.canton,
                    district = item.district
                ) ?: item.copy(createdBy = createdBy)
                dao.upsert(savedEntity)
                return@withContext true
            } else {
                lastErrorMessage = parseErrorMessage(response)
                return@withContext false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastErrorMessage = e.message
            return@withContext false
        }
    }

    override suspend fun delete(id: String): Boolean = withContext(Dispatchers.IO) {
        ensureAuthToken()
        lastErrorMessage = null
        try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                dao.deleteById(id)
                return@withContext true
            } else {
                lastErrorMessage = parseErrorMessage(response)
                return@withContext false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastErrorMessage = e.message
            return@withContext false
        }
    }

    private suspend fun ensureAuthToken() {
        if (ApiClient.authToken.isNullOrEmpty() && userSessionDao != null) {
            val session = userSessionDao.getSession()
            if (session != null && session.token.isNotEmpty()) {
                ApiClient.authToken = session.token
            }
        }
    }

    private fun <T> parseErrorMessage(response: Response<ApiResponse<T>>): String {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!rawBody.isNullOrBlank()) {
            try {
                val type = object : TypeToken<ApiResponse<Any>>() {}.type
                val parsed: ApiResponse<Any>? = gson.fromJson(rawBody, type)
                val parsedMessage = parsed?.message
                if (!parsedMessage.isNullOrBlank()) {
                    return parsedMessage
                }
            } catch (_: Exception) {
                // Fall back to HTTP status when errorBody is not standard JSON.
            }
        }
        return response.body()?.message ?: "HTTP ${response.code()}"
    }
}
