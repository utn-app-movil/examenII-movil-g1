package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.LibEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface LibApiService {

    suspend fun getCatalog(): Response<ApiResponse<LibCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<LibEntity>>>

    suspend fun create( item: LibEntity): Response<ApiResponse<LibEntity>>

    suspend fun update( id: String,  item: LibEntity): Response<ApiResponse<LibEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
