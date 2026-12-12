package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.AppModel

class AppViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<AppModel> {
    private val repository = RepositoryFactory.getAppRepository(application)

    override val itemsFlow = repository.getAllFlow()
    override suspend fun getById(id: String) = repository.getById(id)
    override suspend fun fetchCatalog() = repository.fetchCatalog()
    suspend fun getDoctors(specialty: String) = repository.getDoctors(specialty)
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: AppModel, isNew: Boolean) = repository.save(item, isNew)
    override suspend fun delete(id: String) = repository.delete(id)
}
