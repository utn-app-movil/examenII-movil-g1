package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PayenEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PayenApiService {

    suspend fun getCatalog(): Response<ApiResponse<PayenCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<PayenEntity>>>

    suspend fun create( item: PayenEntity): Response<ApiResponse<PayenEntity>>

    suspend fun update( id: String,  item: PayenEntity): Response<ApiResponse<PayenEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
