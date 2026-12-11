package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.NotifEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface NotifApiService {

    suspend fun getCatalog(): Response<ApiResponse<NotifCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<NotifEntity>>>

    suspend fun create( item: NotifEntity): Response<ApiResponse<NotifEntity>>

    suspend fun update( id: String,  item: NotifEntity): Response<ApiResponse<NotifEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
