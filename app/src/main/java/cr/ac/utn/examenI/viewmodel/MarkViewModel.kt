package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory

import cr.ac.utn.examenI.domain.model.MarkModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MarkViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<MarkModel> {
    private val repository = RepositoryFactory.getMarkRepository(application)

    override val itemsFlow: Flow<List<MarkModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): MarkModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: MarkModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
