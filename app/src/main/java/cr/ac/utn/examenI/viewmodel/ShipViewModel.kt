package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.ShipModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShipViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<ShipModel> {
    lateinit var  repository: IBaseRepository<ShipEntity>

    override val itemsFlow: Flow<List<ShipModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): ShipModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: ShipModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
