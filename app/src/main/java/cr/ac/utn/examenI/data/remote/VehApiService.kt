package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.VehEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface VehApiService {

    suspend fun getCatalog(): Response<ApiResponse<VehCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<VehEntity>>>

    suspend fun create( item: VehEntity): Response<ApiResponse<VehEntity>>

    suspend fun update( id: String, item: VehEntity): Response<ApiResponse<VehEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
