package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.RecruEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface RecruApiService {

    suspend fun getCatalog(): Response<ApiResponse<RecruCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<RecruEntity>>>

    suspend fun create(@Body item: RecruEntity): Response<ApiResponse<RecruEntity>>

    suspend fun update( id: String,  item: RecruEntity): Response<ApiResponse<RecruEntity>>

    suspend fun delete(id: String): Response<ApiResponse<Unit>>
}
