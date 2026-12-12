package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.MarkEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface MarkApiService {

    @GET("api/campaigns/catalog")
    suspend fun getCatalog(): Response<ApiResponse<MarkCatalogDto>>

    @GET("api/campaigns")
    suspend fun getAll(): Response<ApiResponse<List<MarkEntity>>>

    @POST("api/campaigns")
    suspend fun create(@Body item: MarkEntity): Response<ApiResponse<MarkEntity>>

    @PUT("api/campaigns/{id}")
    suspend fun update(@Path("id") id: String, @Body item: MarkEntity): Response<ApiResponse<MarkEntity>>

    @DELETE("api/campaigns/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}