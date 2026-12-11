package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.RecyEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface RecyApiService {

    suspend fun getCatalog(): Response<ApiResponse<RecyCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<RecyEntity>>>

    suspend fun create( item: RecyEntity): Response<ApiResponse<RecyEntity>>

    suspend fun update( id: String,  item: RecyEntity): Response<ApiResponse<RecyEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
