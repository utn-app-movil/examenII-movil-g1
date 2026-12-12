package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.BidApiService
import cr.ac.utn.examenI.data.repository.BidRepository
import cr.ac.utn.examenI.domain.model.BidAmountResult
import cr.ac.utn.examenI.domain.model.BidArticle
import cr.ac.utn.examenI.domain.model.BidModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BidViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<BidModel> {
    private val db = AppDatabase.getInstance(application)
    private val repository = BidRepository(
        db.masterCatalogDao(),
        ApiClient.createService(BidApiService::class.java)
    )

    override val itemsFlow: Flow<List<BidModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }


    private suspend fun ensureAuthToken() {
        if (ApiClient.authToken.isNullOrEmpty()) {
            ApiClient.authToken = db.userSessionDao().getSession()?.token
        }
    }

    override suspend fun getById(id: String): BidModel? {
        ensureAuthToken()
        return repository.getById(id)?.toDomain()
    }

    override suspend fun fetchCatalog(): List<String> {
        ensureAuthToken()
        return repository.fetchCatalog()
    }

    override suspend fun syncList() {
        ensureAuthToken()
        repository.syncList()
    }

    override suspend fun save(item: BidModel, isNew: Boolean): Boolean {
        ensureAuthToken()
        val session = db.userSessionDao().getSession() ?: return false
        return repository.save(item.copy(createdBy = session.userId).toEntity(), isNew)
    }

    override suspend fun delete(id: String): Boolean {
        ensureAuthToken()
        return repository.delete(id)
    }

    suspend fun loadArticles(): List<BidArticle> {
        ensureAuthToken()
        repository.fetchCatalog()
        return repository.getArticles()
    }

    suspend fun getMinimumIncrement(articleCode: String): Double = repository.getMinimumIncrement(articleCode)

    suspend fun isDuplicate(id: String, articleCode: String, amount: Double, excludeRecordId: String?): Boolean {
        ensureAuthToken()
        return repository.isDuplicate(id, articleCode, amount, excludeRecordId)
    }

    suspend fun validateBidAmount(articleCode: String, amount: Double, excludeRecordId: String?): BidAmountResult {
        ensureAuthToken()
        return repository.validateBidAmount(articleCode, amount, excludeRecordId)
    }
}

