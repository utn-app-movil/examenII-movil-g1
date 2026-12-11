package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.FliEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface FliApiService {

    suspend fun getCatalog(): Response<ApiResponse<FliCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<FliEntity>>>

    suspend fun create( item: FliEntity): Response<ApiResponse<FliEntity>>

    suspend fun update( id: String,  item: FliEntity): Response<ApiResponse<FliEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
