package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow

class CliRepository(
    private val dao: CliDao,
    private val catalogDao: MasterCatalogDao,
    private val api: CliApiService,
    private val territoryDao: TerritoryDao? = null,
    private val userSessionDao: UserSessionDao? = null
) : IBaseRepository<CliEntity> {

    var lastErrorCode: Int = 0
        private set

    override fun getAllFlow(): Flow<List<CliEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): CliEntity? = dao.getById(id)

    fun getServicesCatalogFlow(): Flow<List<MasterCatalogEntity>> =
        catalogDao.getByCategoryFlow(CATALOG_CATEGORY)

    suspend fun isCorporateIdDuplicate(corporateId: String, currentRecordId: String?): Boolean {
        val existing = dao.getByCorporateId(corporateId) ?: return false
        return existing.recordId != (currentRecordId ?: "")
    }

    override suspend fun fetchCatalog(): List<String> {
        lastErrorCode = 0
        try {
            ensureAuthToken()
            val response = api.getCatalog()
            if (response.isSuccessful && response.body()?.data != null) {
                val catalog = response.body()!!.data!!

                if (territoryDao != null) {
                    val provinces = catalog.provinces.orEmpty().map {
                        ProvinceEntity(id = it.id, name = it.name)
                    }
                    val cantons = catalog.cantons.orEmpty()
                        .filter { !it.provinceId.isNullOrEmpty() }
                        .map {
                            CantonEntity(
                                id = it.id,
                                provinceId = it.provinceId!!,
                                name = it.name
                            )
                        }
                    val districts = catalog.districts.orEmpty()
                        .filter { !it.cantonId.isNullOrEmpty() }
                        .map {
                            DistrictEntity(
                                id = it.id,
                                cantonId = it.cantonId!!,
                                name = it.name
                            )
                        }

                    if (provinces.isNotEmpty()) territoryDao.upsertProvinces(provinces)
                    if (cantons.isNotEmpty()) territoryDao.upsertCantons(cantons)
                    if (districts.isNotEmpty()) territoryDao.upsertDistricts(districts)
                }

                val services = catalog.services.orEmpty()
                if (services.isNotEmpty()) {
                    catalogDao.clearCategory(CATALOG_CATEGORY)
                    catalogDao.upsertAll(
                        services.map {
                            MasterCatalogEntity(
                                code = it.id.ifEmpty { it.name },
                                category = CATALOG_CATEGORY,
                                description = it.name
                            )
                        }
                    )
                    return services.map { it.name }
                }
            } else {
                lastErrorCode = response.code()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getByCategory(CATALOG_CATEGORY).map { it.description.ifEmpty { it.code } }
    }

    override suspend fun syncList() {
        lastErrorCode = 0
        try {
            ensureAuthToken()
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                val entities = response.body()!!.data!!.map { it.toEntity() }
                dao.deleteAll()
                dao.upsertAll(entities)
            } else {
                lastErrorCode = response.code()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: CliEntity, isNew: Boolean): Boolean {
        lastErrorCode = 0
        return try {
            val session = userSessionDao?.getSession()
            if (session != null && ApiClient.authToken.isNullOrEmpty()) {
                ApiClient.authToken = session.token
            }
            val loggedUserId = session?.userId?.ifEmpty { item.createdBy } ?: item.createdBy
            if (loggedUserId.isEmpty()) {
                lastErrorCode = 401
                return false
            }

            val request = item.toRequestDto(loggedUserId)
            val res = if (isNew) {
                api.create(request)
            } else {
                val targetRecordId = item.recordId.ifEmpty { item.id }
                api.update(targetRecordId, request)
            }

            if (res.isSuccessful && res.body()?.data != null) {
                dao.upsert(res.body()!!.data!!.toEntity())
                true
            } else {
                lastErrorCode = res.code()
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        lastErrorCode = 0
        return try {
            ensureAuthToken()
            val res = api.delete(id)
            if (res.isSuccessful) {
                dao.deleteById(id)
                true
            } else {
                lastErrorCode = res.code()
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun ensureAuthToken() {
        if (ApiClient.authToken.isNullOrEmpty()) {
            val session = userSessionDao?.getSession()
            if (session != null && session.token.isNotEmpty()) {
                ApiClient.authToken = session.token
            }
        }
    }

    companion object {
        const val CATALOG_CATEGORY = "CLI_CATALOG"
    }
}
