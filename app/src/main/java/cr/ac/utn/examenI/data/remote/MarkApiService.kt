package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.MarkEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface MarkApiService {

    suspend fun getCatalog(): Response<ApiResponse<MarkCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<MarkEntity>>>

    suspend fun create( item: MarkEntity): Response<ApiResponse<MarkEntity>>

    suspend fun update( id: String,  item: MarkEntity): Response<ApiResponse<MarkEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
