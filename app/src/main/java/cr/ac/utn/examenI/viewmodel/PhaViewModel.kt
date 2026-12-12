package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.PhaRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory

import cr.ac.utn.examenI.domain.model.PhaModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PhaViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<PhaModel> {
    private val repository: IBaseRepository<PhaEntity> = RepositoryFactory.getPhaRepository(application.applicationContext)
    private val sessionDao = AppDatabase.getInstance(application).userSessionDao()
    private val catalogDao = AppDatabase.getInstance(application).masterCatalogDao()

    override val itemsFlow: Flow<List<PhaModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): PhaModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    suspend fun getCatalogFromRoom(): List<String> =
        catalogDao.getByCategory("PHA_CATALOG").map { it.description }
    override suspend fun syncList() = repository.syncList()

    suspend fun getLastError(): String? = (repository as? PhaRepository)?.lastError

    suspend fun getCurrentUserId(): String? {
        val session = sessionDao.getSession()
        if (session == null || session.token.isEmpty()) return null
        ApiClient.authToken = session.token
        return session.userId
    }

    override suspend fun save(item: PhaModel, isNew: Boolean): Boolean {
        val userId = getCurrentUserId() ?: return false
        return repository.save(item.copy(createdBy = userId).toEntity(), isNew)
    }

    override suspend fun delete(id: String): Boolean {
        if (getCurrentUserId() == null) return false
        return repository.delete(id)
    }
}
