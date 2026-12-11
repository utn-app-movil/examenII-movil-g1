package cr.ac.utn.examenI.data.repository

import kotlinx.coroutines.flow.Flow

interface IBaseRepository<T> {
    fun getAllFlow(): Flow<List<T>>
    suspend fun getById(id: String): T?
    suspend fun fetchCatalog(): List<String>
    suspend fun syncList()
    suspend fun save(item: T, isNew: Boolean): Boolean
    suspend fun delete(id: String): Boolean
}
