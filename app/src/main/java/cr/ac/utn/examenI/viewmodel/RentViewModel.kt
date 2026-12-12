package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.RentApiService
import cr.ac.utn.examenI.data.remote.catalog.RentPropertyDto
import cr.ac.utn.examenI.data.repository.RentRepository
import cr.ac.utn.examenI.domain.model.RentModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RentViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<RentModel> {

    private val database = AppDatabase.getInstance(application)
    private val rentRepository = RentRepository(
        dao = database.rentDao(),
        catalogDao = database.masterCatalogDao(),
        api = ApiClient.createService(RentApiService::class.java),
        territoryDao = database.territoryDao(),
        userSessionDao = database.userSessionDao()
    )

    override val itemsFlow: Flow<List<RentModel>> =
        rentRepository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): RentModel? =
        rentRepository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> =
        rentRepository.fetchCatalog()

    override suspend fun syncList() =
        rentRepository.syncList()

    override suspend fun save(item: RentModel, isNew: Boolean): Boolean =
        rentRepository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean =
        rentRepository.delete(id)

    suspend fun existsDuplicate(id: String, recordId: String?): Boolean =
        rentRepository.existsDuplicate(id, recordId)

    suspend fun getProvinces(): List<ProvinceEntity> =
        rentRepository.getProvinces()

    suspend fun getCantonsByProvince(provinceId: String): List<CantonEntity> =
        rentRepository.getCantonsByProvince(provinceId)

    suspend fun getDistrictsByCanton(cantonId: String): List<DistrictEntity> =
        rentRepository.getDistrictsByCanton(cantonId)

    fun getProperties(): List<RentPropertyDto> =
        rentRepository.getProperties()
}