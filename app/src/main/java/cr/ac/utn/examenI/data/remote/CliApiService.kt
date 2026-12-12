package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.CliCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CliApiService {

    @GET("api/clients/catalog")
    suspend fun getCatalog(): Response<ApiResponse<CliCatalogDto>>

    @GET("api/clients")
    suspend fun getAll(): Response<ApiResponse<List<CliDto>>>

    @POST("api/clients")
    suspend fun create(@Body item: CliRequestDto): Response<ApiResponse<CliDto>>

    @PUT("api/clients/{recordId}")
    suspend fun update(@Path("recordId") recordId: String, @Body item: CliRequestDto): Response<ApiResponse<CliDto>>

    @DELETE("api/clients/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<CliDto>>
}
