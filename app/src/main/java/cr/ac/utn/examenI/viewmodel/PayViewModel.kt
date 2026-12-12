package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.PayRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.PayModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PayViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<PayModel> {
    private val repository = RepositoryFactory.getPayRepository(application) as PayRepository
    private var sessionMessage = ""
    val lastMessage: String get() = sessionMessage.ifBlank { repository.lastMessage }

    override val itemsFlow: Flow<List<PayModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): PayModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    suspend fun positions() = repository.positions()
    suspend fun deductions() = repository.deductions()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: PayModel, isNew: Boolean): Boolean {
        sessionMessage = ""
        val session = AppDatabase.getInstance(getApplication<Application>()).userSessionDao().getSession()
        if (session == null || session.userId.isBlank()) {
            sessionMessage = "Inicie sesión nuevamente."
            return false
        }
        return repository.save(item.copy(createdBy = session.userId).toEntity(), isNew)
    }
    override suspend fun delete(id: String): Boolean {
        sessionMessage = ""
        return repository.delete(id)
    }
}
