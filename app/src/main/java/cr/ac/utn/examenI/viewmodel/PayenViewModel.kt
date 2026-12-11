package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.PayenModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PayenViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<PayenModel> {
    lateinit var  repository: IBaseRepository<PayenEntity>

    override val itemsFlow: Flow<List<PayenModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): PayenModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: PayenModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
