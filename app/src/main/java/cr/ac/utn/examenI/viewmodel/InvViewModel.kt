package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.repository.InvRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.InvModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class InvViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<InvModel> {

    private val repository: InvRepository =
        RepositoryFactory.getInvRepository(application) as InvRepository
    private val userSessionDao = AppDatabase.getInstance(application).userSessionDao()

    override val itemsFlow: Flow<List<InvModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): InvModel? = repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    override suspend fun syncList() = repository.syncList()

    override suspend fun save(item: InvModel, isNew: Boolean): Boolean {
        val userId = userSessionDao.getSession()?.userId
        if (userId.isNullOrEmpty()) return false
        return repository.save(item.copy(createdBy = userId).toEntity(), isNew)
    }

    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun isProductCodeTaken(productCode: String, excludeRecordId: String?): Boolean =
        repository.isProductCodeTaken(productCode, excludeRecordId)
}