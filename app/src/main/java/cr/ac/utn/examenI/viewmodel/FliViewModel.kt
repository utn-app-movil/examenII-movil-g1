package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.FliEntity
import cr.ac.utn.examenI.data.local.toDto
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.repository.FliRepository
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.FliModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FliViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<FliModel> {
    var repository: IBaseRepository<FliEntity> = RepositoryFactory.getFliRepository(application)

    val lastError: String?
        get() = (repository as? FliRepository)?.lastErrorMessage

    override val itemsFlow: Flow<List<FliModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): FliModel? = repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    suspend fun fetchAirlinesCatalog(): List<String> {
        return (repository as? FliRepository)?.fetchAirlinesCatalog() ?: emptyList()
    }

    override suspend fun syncList() = repository.syncList()

    override suspend fun save(item: FliModel, isNew: Boolean): Boolean {
        val repo = (repository as? FliRepository)
        return if (repo != null) {
            repo.saveDto(item.toDto(), isNew)
        } else {
            repository.save(item.toEntity(), isNew)
        }
    }

    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
