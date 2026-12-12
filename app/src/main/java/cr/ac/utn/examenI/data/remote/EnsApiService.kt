package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.EnsEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface EnsApiService {

    @GET("api/lab-tests/catalog")
    suspend fun getCatalog(): Response<ApiResponse<EnsCatalogDto>>

    @GET("api/lab-tests")
    suspend fun getAll(): Response<ApiResponse<List<EnsEntity>>>

    @POST("api/lab-tests")
    suspend fun create(
        @Body item: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<EnsEntity>>

    @PUT("api/lab-tests/{recordId}")
    suspend fun update(
        @Path("recordId") id: String,
        @Body item: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<EnsEntity>>

    @DELETE("api/lab-tests/{recordId}")
    suspend fun delete(
        @Path("recordId") id: String
    ): Response<ApiResponse<Unit>>
}