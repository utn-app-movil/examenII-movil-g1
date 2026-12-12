package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.EveEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.EveApiService
import cr.ac.utn.examenI.data.remote.catalog.EveVenueCatalogItem
import cr.ac.utn.examenI.data.repository.EveRepository
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.domain.model.EveModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * ViewModel for Event Registration list and CRUD screens.
 */
class EveViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<EveModel> {

    private val database = AppDatabase.getInstance(application)
    private val eveRepository = EveRepository(
        dao = database.eveDao(),
        catalogDao = database.masterCatalogDao(),
        api = ApiClient.createService(EveApiService::class.java),
        territoryDao = database.territoryDao(),
        userSessionDao = database.userSessionDao()
    )

    val repository: IBaseRepository<EveEntity> = eveRepository

    override val itemsFlow: Flow<List<EveModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): EveModel? = repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    override suspend fun syncList() = repository.syncList()

    override suspend fun save(item: EveModel, isNew: Boolean): Boolean =
        repository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean = repository.delete(id)

    fun getLastErrorMessage(): String? = eveRepository.lastErrorMessage

    suspend fun getProvinces(): List<ProvinceEntity> = eveRepository.getProvinces()

    suspend fun getCantons(provinceId: String): List<CantonEntity> =
        eveRepository.getCantons(provinceId)

    suspend fun getDistricts(cantonId: String): List<DistrictEntity> =
        eveRepository.getDistricts(cantonId)

    suspend fun getVenueCatalog(): List<EveVenueCatalogItem> = eveRepository.getVenueCatalog()

    suspend fun findSeatConflict(
        venue: String,
        eventDateTime: String,
        seatNumber: String,
        excludeRecordId: String
    ): EveModel? = eveRepository.findSeatConflict(venue, eventDateTime, seatNumber, excludeRecordId)?.toDomain()

    suspend fun findPersonEventConflict(
        personId: String,
        venue: String,
        eventDateTime: String,
        excludeRecordId: String
    ): EveModel? = eveRepository.findPersonEventConflict(personId, venue, eventDateTime, excludeRecordId)?.toDomain()
}
