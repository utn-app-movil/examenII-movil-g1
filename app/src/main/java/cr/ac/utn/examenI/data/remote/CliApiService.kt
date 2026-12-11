package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.CliEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface CliApiService {

    suspend fun getCatalog(): Response<ApiResponse<CliCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<CliEntity>>>

    suspend fun create( item: CliEntity): Response<ApiResponse<CliEntity>>

    suspend fun update( id: String,  item: CliEntity): Response<ApiResponse<CliEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
