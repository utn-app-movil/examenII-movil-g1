package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.ExchEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface ExchApiService {

    suspend fun getCatalog(): Response<ApiResponse<ExchCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<ExchEntity>>>

    suspend fun create( item: ExchEntity): Response<ApiResponse<ExchEntity>>

    suspend fun update(id: String,  item: ExchEntity): Response<ApiResponse<ExchEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
