package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.CliApiService
import cr.ac.utn.examenI.data.repository.CliRepository
import cr.ac.utn.examenI.domain.model.CliModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CliViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<CliModel> {
    private val db = AppDatabase.getInstance(application)
    val repository: CliRepository = CliRepository(
        db.cliDao(),
        db.masterCatalogDao(),
        ApiClient.createService(CliApiService::class.java),
        db.territoryDao(),
        db.userSessionDao()
    )

    val lastErrorMessage: String?
        get() = repository.lastErrorMessage

    val servicesCatalogFlow: Flow<List<MasterCatalogEntity>> = repository.getServicesCatalogFlow()

    override val itemsFlow: Flow<List<CliModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): CliModel? = repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    override suspend fun syncList() = repository.syncList()

    override suspend fun save(item: CliModel, isNew: Boolean): Boolean =
        repository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean = repository.delete(id)

    fun getProvincesFlow(): Flow<List<ProvinceEntity>> = db.territoryDao().getAllProvincesFlow()

    suspend fun getCantonsByProvince(provinceId: String): List<CantonEntity> =
        db.territoryDao().getCantonsByProvince(provinceId)

    suspend fun getDistrictsByCanton(cantonId: String): List<DistrictEntity> =
        db.territoryDao().getDistrictsByCanton(cantonId)

    suspend fun isCorporateIdDuplicate(corporateId: String, currentRecordId: String?): Boolean =
        repository.isCorporateIdDuplicate(corporateId, currentRecordId)
}
