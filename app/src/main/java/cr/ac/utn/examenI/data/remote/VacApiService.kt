package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.VacEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface VacApiService {

    suspend fun getCatalog(): Response<ApiResponse<VacCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<VacEntity>>>

    suspend fun create( item: VacEntity): Response<ApiResponse<VacEntity>>

    suspend fun update( id: String,  item: VacEntity): Response<ApiResponse<VacEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
