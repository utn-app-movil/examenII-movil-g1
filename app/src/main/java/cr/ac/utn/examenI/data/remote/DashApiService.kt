package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.DashEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface DashApiService {

    @GET("api/dashboard/catalog")
    suspend fun getCatalog(): Response<ApiResponse<DashCatalogDto>>

    @GET("api/dashboard")
    suspend fun getAll(): Response<ApiResponse<List<DashEntity>>>

    @POST("api/dashboard")
    suspend fun create(@Body item: DashEntity): Response<ApiResponse<DashEntity>>

    @PUT("api/dashboard/{id}")
    suspend fun update(@Path("id") id: String, @Body item: DashEntity): Response<ApiResponse<DashEntity>>

    @DELETE("api/dashboard/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}