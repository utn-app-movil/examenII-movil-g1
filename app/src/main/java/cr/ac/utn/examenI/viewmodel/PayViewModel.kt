package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.PayModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PayViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<PayModel> {
    lateinit var  repository: IBaseRepository<PayEntity>

    override val itemsFlow: Flow<List<PayModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): PayModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: PayModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
