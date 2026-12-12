package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PayenEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PayenApiService {

    @GET("api/insurance-payments/catalog")
    suspend fun getCatalog(): Response<ApiResponse<PayenCatalogDto>>

    @GET("api/insurance-payments")
    suspend fun getAll(): Response<ApiResponse<List<PayenEntity>>>

    @POST("api/insurance-payments")
    suspend fun create(@Body item: PayenRequestDto): Response<ApiResponse<PayenEntity>>

    @PUT("api/insurance-payments/{recordId}")
    suspend fun update(@Path("recordId") recordId: String, @Body item: PayenRequestDto): Response<ApiResponse<PayenEntity>>

    @DELETE("api/insurance-payments/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<Unit>>
}