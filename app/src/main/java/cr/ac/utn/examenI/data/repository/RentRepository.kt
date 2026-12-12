package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.MasterCatalogDao
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.local.RentDao
import cr.ac.utn.examenI.data.local.RentEntity
import cr.ac.utn.examenI.data.local.TerritoryDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.remote.RentApiService
import cr.ac.utn.examenI.data.remote.catalog.RentPropertyDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RentRepository(
    private val dao: RentDao,
    private val catalogDao: MasterCatalogDao,
    private val api: RentApiService,
    private val territoryDao: TerritoryDao? = null,
    private val userSessionDao: UserSessionDao? = null
) : IBaseRepository<RentEntity> {

    companion object {
        private const val RENT_PROPERTY_CATEGORY = "RENT_PROPERTY"
    }

    private val _remoteItemsFlow = MutableStateFlow<List<RentEntity>>(emptyList())
    private var cachedProperties: List<RentPropertyDto> = emptyList()

    override fun getAllFlow(): Flow<List<RentEntity>> = _remoteItemsFlow.asStateFlow()

    override suspend fun getById(id: String): RentEntity? {
        val inMemory = _remoteItemsFlow.value.firstOrNull { it.recordId == id || it.id == id }
        if (inMemory != null) return inMemory

        try {
            val response = api.getAll()
            if (response.isSuccessful) {
                val remoteList = response.body()?.data.orEmpty()
                _remoteItemsFlow.value = remoteList
                return remoteList.firstOrNull { it.recordId == id || it.id == id }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalogData = response.body()?.data
            if (response.isSuccessful && catalogData != null) {
                territoryDao?.let { tDao ->
                    if (catalogData.provinces.isNotEmpty()) {
                        tDao.upsertProvinces(
                            catalogData.provinces.map { ProvinceEntity(id = it.id, name = it.name) }
                        )
                    }
                    if (catalogData.cantons.isNotEmpty()) {
                        tDao.upsertCantons(
                            catalogData.cantons.map {
                                CantonEntity(
                                    id = it.id,
                                    provinceId = it.provinceId.orEmpty(),
                                    name = it.name
                                )
                            }
                        )
                    }
                    if (catalogData.districts.isNotEmpty()) {
                        tDao.upsertDistricts(
                            catalogData.districts.map {
                                DistrictEntity(
                                    id = it.id,
                                    cantonId = it.cantonId.orEmpty(),
                                    name = it.name
                                )
                            }
                        )
                    }
                }

                cachedProperties = catalogData.properties
                if (catalogData.properties.isNotEmpty()) {
                    catalogDao.upsertAll(
                        catalogData.properties.map { prop ->
                            MasterCatalogEntity(
                                code = prop.code,
                                category = RENT_PROPERTY_CATEGORY,
                                description = "${prop.name}|${prop.province}|${prop.canton}|${prop.district}|${prop.type}"
                            )
                        }
                    )
                    return catalogData.properties.map { it.toDisplayLabel() }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val localProps = catalogDao.getByCategory(RENT_PROPERTY_CATEGORY)
        if (cachedProperties.isEmpty() && localProps.isNotEmpty()) {
            cachedProperties = localProps.map { entity ->
                val parts = entity.description.split("|")
                RentPropertyDto(
                    code = entity.code,
                    name = parts.getOrElse(0) { entity.code },
                    province = parts.getOrElse(1) { "" },
                    canton = parts.getOrElse(2) { "" },
                    district = parts.getOrElse(3) { "" },
                    type = parts.getOrElse(4) { "" }
                )
            }
        }
        return cachedProperties.map { it.toDisplayLabel() }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                _remoteItemsFlow.value = response.body()!!.data!!
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: RentEntity, isNew: Boolean): Boolean {
        return try {
            val sessionUser = userSessionDao?.getSession()
            val resolvedCreatedBy = item.createdBy.ifBlank {
                sessionUser?.userId?.ifBlank { sessionUser.email } ?: "USR-001"
            }

            val payload = if (isNew) {
                item.copy(recordId = "", createdBy = resolvedCreatedBy)
            } else {
                item.copy(
                    createdBy = resolvedCreatedBy,
                    updatedBy = resolvedCreatedBy
                )
            }

            val targetId = payload.recordId.ifBlank { payload.id }
            val response = if (isNew) {
                api.create(payload)
            } else {
                api.update(targetId, payload)
            }

            if (response.isSuccessful) {
                syncList()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val targetRecordId = _remoteItemsFlow.value
                .firstOrNull { it.recordId == id || it.id == id }
                ?.recordId
                ?.ifBlank { id } ?: id

            val response = api.delete(targetRecordId)
            if (response.isSuccessful) {
                syncList()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun existsDuplicate(id: String, recordId: String?): Boolean {
        if (_remoteItemsFlow.value.isEmpty()) {
            syncList()
        }
        return _remoteItemsFlow.value.any { existing ->
            existing.id.equals(id, ignoreCase = true) &&
                    existing.recordId != recordId &&
                    existing.id != recordId
        }
    }

    suspend fun getProvinces(): List<ProvinceEntity> =
        territoryDao?.getAllProvinces().orEmpty()

    suspend fun getCantonsByProvince(provinceId: String): List<CantonEntity> =
        territoryDao?.getCantonsByProvince(provinceId).orEmpty()

    suspend fun getDistrictsByCanton(cantonId: String): List<DistrictEntity> =
        territoryDao?.getDistrictsByCanton(cantonId).orEmpty()

    fun getProperties(): List<RentPropertyDto> = cachedProperties
}