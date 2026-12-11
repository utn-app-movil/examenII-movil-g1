package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.WatEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface WatApiService {

    suspend fun getCatalog(): Response<ApiResponse<WatCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<WatEntity>>>

    suspend fun create( item: WatEntity): Response<ApiResponse<WatEntity>>

    suspend fun update( id: String, item: WatEntity): Response<ApiResponse<WatEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
