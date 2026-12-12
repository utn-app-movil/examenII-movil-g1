package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.LibEntity
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.LibModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<LibModel> {

    // Must be initialized BEFORE itemsFlow (was a lateinit used in an initializer -> crash)
    private val repository: IBaseRepository<LibEntity> = RepositoryFactory.getLibRepository(application)
    private val sessionDao = AppDatabase.getInstance(application).userSessionDao()

    override val itemsFlow: Flow<List<LibModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): LibModel? = repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> {
        ensureAuth()
        return repository.fetchCatalog()
    }

    override suspend fun syncList() {
        ensureAuth()
        repository.syncList()
    }

    override suspend fun save(item: LibModel, isNew: Boolean): Boolean {
        ensureAuth()
        val entity = item.toEntity()
        val stamped = if (entity.createdBy.isBlank()) {
            entity.copy(createdBy = sessionDao.getSession()?.userId.orEmpty())
        } else entity
        return repository.save(stamped, isNew)
    }

    override suspend fun delete(id: String): Boolean {
        ensureAuth()
        return repository.delete(id)
    }

    private suspend fun ensureAuth() {
        if (ApiClient.authToken.isNullOrEmpty()) {
            ApiClient.authToken = sessionDao.getSession()?.token
        }
    }
}