package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.ProdEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface ProdApiService {

    suspend fun getCatalog(): Response<ApiResponse<ProdCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<ProdEntity>>>

    suspend fun create( item: ProdEntity): Response<ApiResponse<ProdEntity>>

    suspend fun update( id: String,  item: ProdEntity): Response<ApiResponse<ProdEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
