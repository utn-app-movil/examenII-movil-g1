package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.BidEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface BidApiService {

    suspend fun getCatalog(): Response<ApiResponse<BidCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<BidEntity>>>

    suspend fun create( item: BidEntity): Response<ApiResponse<BidEntity>>

    suspend fun update( id: String,  item: BidEntity): Response<ApiResponse<BidEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
