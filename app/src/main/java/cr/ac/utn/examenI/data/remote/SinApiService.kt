package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.SinEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface SinApiService {

    @GET("api/sinpe-transactions/catalog")
    suspend fun getCatalog(): Response<ApiResponse<SinCatalogDto>>

    @GET("api/sinpe-transactions")
    suspend fun getAll(): Response<ApiResponse<List<SinEntity>>>

    @POST("api/sinpe-transactions")
    suspend fun create(@Body item: SinEntity): Response<ApiResponse<SinEntity>>

    @PUT("api/sinpe-transactions/{recordId}")
    suspend fun update(@Path("recordId") id: String, @Body item: SinEntity): Response<ApiResponse<SinEntity>>

    @DELETE("api/sinpe-transactions/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<Unit>>
}
