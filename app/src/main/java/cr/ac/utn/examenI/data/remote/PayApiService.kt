package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PayEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PayApiService {

    suspend fun getCatalog(): Response<ApiResponse<PayCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<PayEntity>>>

    suspend fun create( item: PayEntity): Response<ApiResponse<PayEntity>>

    suspend fun update( id: String,  item: PayEntity): Response<ApiResponse<PayEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
