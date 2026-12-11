package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.LicEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface LicApiService {

    suspend fun getCatalog(): Response<ApiResponse<LicCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<LicEntity>>>

    suspend fun create( item: LicEntity): Response<ApiResponse<LicEntity>>

    suspend fun update( id: String,  item: LicEntity): Response<ApiResponse<LicEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
