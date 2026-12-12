package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.ExchEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface ExchApiService {

    @GET("api/exchanges/catalog")
    suspend fun getCatalog(): Response<ApiResponse<ExchCatalogDto>>

    @GET("api/currencies/rates")
    suspend fun getRates(): Response<ApiResponse<List<ExchangeRateDto>>>

    @GET("api/exchanges")
    suspend fun getAll(): Response<ApiResponse<List<ExchEntity>>>

    @POST("api/exchanges")
    suspend fun create(@Body item: ExchEntity): Response<ApiResponse<ExchEntity>>

    @PUT("api/exchanges/{id}")
    suspend fun update(@Path("id") id: String, @Body item: ExchEntity): Response<ApiResponse<ExchEntity>>

    @DELETE("api/exchanges/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
