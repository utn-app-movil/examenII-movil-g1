package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.FliCatalogDto
import cr.ac.utn.examenI.data.remote.dto.FliDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FliApiService {
    @GET("api/flights/catalog")
    suspend fun getCatalog(): Response<ApiResponse<FliCatalogDto>>

    @GET("api/flights")
    suspend fun getAll(): Response<ApiResponse<List<FliDto>>>

    @POST("api/flights")
    suspend fun create(@Body item: FliDto): Response<ApiResponse<FliDto>>

    @PUT("api/flights/{id}")
    suspend fun update(@Path("id") id: String, @Body item: FliDto): Response<ApiResponse<FliDto>>

    @DELETE("api/flights/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
