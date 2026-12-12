package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ExchApiService
import cr.ac.utn.examenI.data.repository.ExchRepository
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.domain.model.ExchModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ExchViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<ExchModel> {
    private val appDb = AppDatabase.getInstance(application)
    private val api = ApiClient.createService(ExchApiService::class.java)

    val exchRepository = ExchRepository(appDb.exchDao(), appDb.exchCatalogDao(), api)
    val repository: IBaseRepository<ExchEntity> = exchRepository

    private val _remoteItems = MutableStateFlow<List<ExchModel>>(emptyList())
    val remoteItems: StateFlow<List<ExchModel>> = _remoteItems.asStateFlow()

    val currenciesFlow: Flow<List<ExchCurrencyEntity>> = exchRepository.getCurrenciesFlow()
    val banksFlow: Flow<List<ExchBankEntity>> = exchRepository.getBanksFlow()
    val ratesFlow: Flow<List<ExchRateEntity>> = exchRepository.getRatesFlow()

    override val itemsFlow: Flow<List<ExchModel>> = remoteItems
    override suspend fun getById(id: String): ExchModel? {
        return _remoteItems.value.find { it.id == id || it.recordId == id } ?: repository.getById(id)?.toDomain()
    }
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    override suspend fun syncList() {
        loadRemoteExchanges()
    }

    suspend fun loadRemoteExchanges(): List<ExchModel> {
        val list = exchRepository.fetchExchangesFromApi()
        _remoteItems.value = list
        return list
    }

    suspend fun getCurrentUserId(): String? {
        return try {
            val session = appDb.userSessionDao().getSession()
            if (session != null && session.userId.isNotEmpty()) session.userId else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveWithDetails(item: ExchModel, isNew: Boolean): Pair<Boolean, String> {
        return exchRepository.saveWithDetails(item.toEntity(), isNew)
    }

    suspend fun deleteWithDetails(id: String, altId: String = ""): Pair<Boolean, String> {
        return exchRepository.deleteWithDetails(id, altId)
    }

    override suspend fun save(item: ExchModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun syncCatalog() = exchRepository.syncCatalog()
    suspend fun getRateByCode(code: String): ExchRateEntity? = exchRepository.getRateByCode(code)
}
