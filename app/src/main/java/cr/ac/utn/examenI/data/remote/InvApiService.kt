package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.InvEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface InvApiService {

    suspend fun getCatalog(): Response<ApiResponse<InvCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<InvEntity>>>

    suspend fun create( item: InvEntity): Response<ApiResponse<InvEntity>>

    suspend fun update( id: String,  item: InvEntity): Response<ApiResponse<InvEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
