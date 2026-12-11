package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.EnsEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface EnsApiService {

    suspend fun getCatalog(): Response<ApiResponse<EnsCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<EnsEntity>>>

    suspend fun create( item: EnsEntity): Response<ApiResponse<EnsEntity>>

    suspend fun update( id: String,  item: EnsEntity): Response<ApiResponse<EnsEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
