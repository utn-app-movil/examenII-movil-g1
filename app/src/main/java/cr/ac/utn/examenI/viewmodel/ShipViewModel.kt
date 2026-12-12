package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ShipApiService
import cr.ac.utn.examenI.data.repository.ShipRepository
import cr.ac.utn.examenI.domain.model.ShipModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShipViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<ShipModel> {

    private val db = AppDatabase.getInstance(application)

    private val api = ApiClient.createService(ShipApiService::class.java)

    private val repository = ShipRepository(
        db.shipDao(),
        db.masterCatalogDao(),
        api
    )

    override val itemsFlow: Flow<List<ShipModel>> =
        repository.getAllFlow().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getById(id: String): ShipModel? =
        repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> =
        repository.fetchCatalog()

    suspend fun getProducts(): List<String> =
        repository.getProducts()

    suspend fun existsContainer(
        containerNum: String,
        currentId: String?
    ): Boolean? {
        return repository.existsContainer(containerNum, currentId)
    }

    override suspend fun syncList() =
        repository.syncList()

    override suspend fun save(
        item: ShipModel,
        isNew: Boolean
    ): Boolean {

        val session = db.userSessionDao().getSession()

        if (session == null || session.userId.isEmpty()) {
            return false
        }

        val model = item.copy(
            createdBy = session.userId
        )

        return repository.save(model.toEntity(), isNew)
    }

    override suspend fun delete(id: String): Boolean =
        repository.delete(id)
}
