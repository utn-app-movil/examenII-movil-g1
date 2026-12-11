package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.RecyModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecyViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<RecyModel> {
    lateinit var  repository: IBaseRepository<RecyEntity>

    override val itemsFlow: Flow<List<RecyModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): RecyModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: RecyModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
