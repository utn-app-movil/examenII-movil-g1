package cr.ac.utn.examenI.data.remote

import com.google.gson.JsonElement
import cr.ac.utn.examenI.data.remote.catalog.PayCatalogDto
import retrofit2.Response
import retrofit2.http.*

interface PayApiService {
    @GET("api/payroll/catalog")
    suspend fun getCatalog(): Response<ApiResponse<PayCatalogDto>>

    @GET("api/payroll")
    suspend fun getAll(): Response<ApiResponse<List<PayRemoteRecord>>>

    @GET("api/payroll/{recordId}")
    suspend fun getById(@Path("recordId") id: String): Response<ApiResponse<PayRemoteRecord>>

    @POST("api/payroll")
    suspend fun create(@Body item: PayRequest): Response<ApiResponse<PayRemoteRecord>>

    @PUT("api/payroll/{recordId}")
    suspend fun update(@Path("recordId") id: String, @Body item: PayRequest): Response<ApiResponse<PayRemoteRecord>>

    @DELETE("api/payroll/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<PayRemoteRecord>>

    @GET("api/currencies/rates")
    suspend fun getCurrencyRates(): Response<ApiResponse<JsonElement>>
}
