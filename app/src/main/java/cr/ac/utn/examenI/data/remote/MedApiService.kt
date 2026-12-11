package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.MedEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface MedApiService {

    suspend fun getCatalog(): Response<ApiResponse<MedCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<MedEntity>>>

    suspend fun create( item: MedEntity): Response<ApiResponse<MedEntity>>

    suspend fun update( id: String,  item: MedEntity): Response<ApiResponse<MedEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
