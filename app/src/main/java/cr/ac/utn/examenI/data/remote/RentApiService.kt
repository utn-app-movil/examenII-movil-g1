package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.RentEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface RentApiService {

    suspend fun getCatalog(): Response<ApiResponse<RentCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<RentEntity>>>

    suspend fun create(@Body item: RentEntity): Response<ApiResponse<RentEntity>>

    suspend fun update(id: String, item: RentEntity): Response<ApiResponse<RentEntity>>

    suspend fun delete(id: String): Response<ApiResponse<Unit>>
}
