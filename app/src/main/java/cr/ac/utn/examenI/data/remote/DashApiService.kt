package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.DashEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface DashApiService {

    suspend fun getCatalog(): Response<ApiResponse<DashCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<DashEntity>>>

    suspend fun create( item: DashEntity): Response<ApiResponse<DashEntity>>

    suspend fun update( id: String,  item: DashEntity): Response<ApiResponse<DashEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
