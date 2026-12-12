package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.RecruModel

class RecruViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<RecruModel> {
    private val repository = RepositoryFactory.getRecruRepository(application)

    override val itemsFlow = repository.getAllFlow()
    override suspend fun getById(id: String) = repository.getById(id)
    override suspend fun fetchCatalog() = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: RecruModel, isNew: Boolean) = repository.save(item, isNew)
    override suspend fun delete(id: String) = repository.delete(id)

    suspend fun getVacancies() = repository.getVacancies()
    suspend fun getDegrees() = repository.getDegrees()
}
