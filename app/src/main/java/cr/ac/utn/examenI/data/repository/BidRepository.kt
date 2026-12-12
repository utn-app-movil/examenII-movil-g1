package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import cr.ac.utn.examenI.domain.model.BidAmountResult
import cr.ac.utn.examenI.domain.model.BidArticle
import cr.ac.utn.examenI.util.BidConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException


class BidRepository(
    private val catalogDao: MasterCatalogDao,
    private val api: BidApiService
) : IBaseRepository<BidEntity> {

    private val items = MutableStateFlow<List<BidEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<BidEntity>> = items.asStateFlow()

    override suspend fun getById(id: String): BidEntity? {
        findLoaded(id)?.let { return it }
        runCatching { syncList() }
        return findLoaded(id)
    }

    private fun findLoaded(key: String): BidEntity? =
        items.value.firstOrNull { it.recordId == key } ?: items.value.firstOrNull { it.id == key }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalog = response.body()?.data
            val articles = catalog?.articles.orEmpty()
            if (response.isSuccessful && articles.isNotEmpty()) {
                val increments = catalog?.minimumIncrements.orEmpty()
                catalogDao.clearCategory(BidConstants.CATEGORY_ARTICLE)
                catalogDao.clearCategory(BidConstants.CATEGORY_INCREMENT)
                catalogDao.upsertAll(
                    articles.map {
                        MasterCatalogEntity(it.code, BidConstants.CATEGORY_ARTICLE, it.name, it.basePrice)
                    } + increments.map {
                        MasterCatalogEntity(incrementKey(it.articleCode), BidConstants.CATEGORY_INCREMENT, it.articleCode, it.minIncrement)
                    }
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getByCategory(BidConstants.CATEGORY_ARTICLE).map { it.code }
    }

    suspend fun getArticles(): List<BidArticle> =
        catalogDao.getByCategory(BidConstants.CATEGORY_ARTICLE)
            .map { BidArticle(it.code, it.description, it.numericValue ?: 0.0) }

    suspend fun getMinimumIncrement(articleCode: String): Double =
        catalogDao.getByCategory(BidConstants.CATEGORY_INCREMENT)
            .firstOrNull { it.code == incrementKey(articleCode) }?.numericValue ?: 0.0

    override suspend fun syncList() {
        val response = api.getAll()
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw IOException(response.message())
        items.value = data
    }

    override suspend fun save(item: BidEntity, isNew: Boolean): Boolean {
        return try {
            val response = if (isNew) api.create(item) else api.update(pathId(item), item)
            if (response.isSuccessful) runCatching { syncList() }
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val target = findLoaded(id)
            val response = api.delete(target?.let { pathId(it) } ?: id)
            if (response.isSuccessful) items.value = items.value.filterNot { it === target }
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun isDuplicate(id: String, articleCode: String, amount: Double, excludeRecordId: String?): Boolean {
        runCatching { syncList() }
        return items.value.any {
            it.id == id && it.articleCode == articleCode && it.bidAmount == amount &&
                    (excludeRecordId.isNullOrEmpty() || it.recordId != excludeRecordId)
        }
    }

    suspend fun validateBidAmount(articleCode: String, amount: Double, excludeRecordId: String?): BidAmountResult {
        runCatching { syncList() }
        val previousMax = items.value
            .filter { it.articleCode == articleCode && (excludeRecordId.isNullOrEmpty() || it.recordId != excludeRecordId) }
            .maxOfOrNull { it.bidAmount }
            ?: return BidAmountResult.Valid
        if (amount <= previousMax) return BidAmountResult.NotHigherThanPrevious(previousMax)
        val minimumRequired = previousMax + getMinimumIncrement(articleCode)
        if (amount < minimumRequired) return BidAmountResult.BelowMinimumIncrement(minimumRequired)
        return BidAmountResult.Valid
    }

    private fun pathId(item: BidEntity) = item.recordId.ifEmpty { item.id }
    private fun incrementKey(articleCode: String) =
        BidConstants.CATEGORY_INCREMENT + BidConstants.KEY_SEPARATOR + articleCode
}