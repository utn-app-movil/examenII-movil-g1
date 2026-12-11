package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.AppEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface AppApiService {

    suspend fun getCatalog(): Response<ApiResponse<AppCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<AppEntity>>>

    suspend fun create( item: AppEntity): Response<ApiResponse<AppEntity>>

    suspend fun update( id: String,  item: AppEntity): Response<ApiResponse<AppEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
