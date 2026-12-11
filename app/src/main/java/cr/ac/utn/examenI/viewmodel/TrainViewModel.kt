package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.TrainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrainViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<TrainModel> {
    lateinit var repository: IBaseRepository<TrainEntity>

    override val itemsFlow: Flow<List<TrainModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): TrainModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: TrainModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
