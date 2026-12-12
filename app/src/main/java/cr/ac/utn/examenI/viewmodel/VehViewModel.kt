package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.R
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.VehApiService
import cr.ac.utn.examenI.data.repository.VehRepository
import cr.ac.utn.examenI.domain.model.VehModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VehViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<VehModel> {
    private val database = AppDatabase.getInstance(application)
    private val repository = VehRepository(database.vehDao(), database.masterCatalogDao(), ApiClient.createService(VehApiService::class.java))

    override val itemsFlow: Flow<List<VehModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): VehModel? {
        loadSession()
        return repository.getById(id)?.toDomain()
    }

    override suspend fun fetchCatalog(): List<String> {
        loadSession()
        return repository.fetchCatalog()
    }

    override suspend fun syncList() {
        loadSession()
        repository.syncList()
    }

    override suspend fun save(item: VehModel, isNew: Boolean): Boolean = saveRecord(item, isNew).isSuccess

    override suspend fun delete(id: String): Boolean = deleteRecord(id).isSuccess

    suspend fun getBrands(): List<String> = repository.getBrands()

    suspend fun getVehicleTypes(): List<String> = repository.getVehicleTypes()

    suspend fun saveRecord(item: VehModel, isNew: Boolean): Result<VehModel> {
        val session = loadSession()
            ?: return Result.failure(Exception(getApplication<Application>().getString(R.string.veh_session_error)))
        return repository.saveRecord(item.copy(createdBy = session.userId).toEntity(), isNew).map { it.toDomain() }
    }

    suspend fun deleteRecord(id: String): Result<Unit> {
        loadSession()
        return repository.deleteRecord(id)
    }

    // The token only lives in memory; if the process was restarted it is restored from user_session.
    private suspend fun loadSession(): UserSessionEntity? {
        val session = database.userSessionDao().getSession()
        if (ApiClient.authToken.isNullOrEmpty() && session != null) {
            ApiClient.authToken = session.token
        }
        return session
    }
}
