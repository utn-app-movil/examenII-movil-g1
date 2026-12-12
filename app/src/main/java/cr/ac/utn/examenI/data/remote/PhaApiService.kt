package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PhaEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PhaApiService {

    @GET("api/pharmacy-stock/catalog")
    suspend fun getCatalog(): Response<ApiResponse<PhaCatalogDto>>

    @GET("api/pharmacy-stock")
    suspend fun getAll(): Response<ApiResponse<List<PhaEntity>>>

    @POST("api/pharmacy-stock")
    suspend fun create(@Body item: PhaEntity): Response<ApiResponse<PhaEntity>>

    @PUT("api/pharmacy-stock/{recordId}")
    suspend fun update(@Path("recordId") id: String, @Body item: PhaEntity): Response<ApiResponse<PhaEntity>>

    @DELETE("api/pharmacy-stock/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<Unit>>
}
