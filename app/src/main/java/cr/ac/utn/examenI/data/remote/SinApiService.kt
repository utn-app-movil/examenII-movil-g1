package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.SinEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface SinApiService {

    suspend fun getCatalog(): Response<ApiResponse<SinCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<SinEntity>>>

    suspend fun create( item: SinEntity): Response<ApiResponse<SinEntity>>

    suspend fun update( id: String, item: SinEntity): Response<ApiResponse<SinEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
