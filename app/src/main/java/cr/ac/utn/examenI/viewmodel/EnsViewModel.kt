package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.EnsApiService
import cr.ac.utn.examenI.data.repository.EnsRepository
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.domain.model.EnsModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EnsViewModel(application: Application) :
    AndroidViewModel(application), IBaseViewModel<EnsModel> {

    private val db = AppDatabase.getInstance(application)

    private val repository: EnsRepository =
        EnsRepository(
            db.ensDao(),
            db.masterCatalogDao(),
            ApiClient.createService(EnsApiService::class.java)
        )

    suspend fun getCompanies(): List<String> =
        repository.getCompanies()

    suspend fun getInsuranceTypes(): List<String> =
        repository.getInsuranceTypes()

    override val itemsFlow: Flow<List<EnsModel>> =
        repository.getAllFlow().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getById(id: String): EnsModel? =
        repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> =
        repository.fetchCatalog()

    override suspend fun syncList() =
        repository.syncList()

    override suspend fun save(item: EnsModel, isNew: Boolean): Boolean =
        repository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean =
        repository.delete(id)

    fun getErrorMessage(): String =
        repository.errorMessage
}