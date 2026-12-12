package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.RentEntity
import cr.ac.utn.examenI.data.remote.catalog.RentCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RentApiService {

    @GET("api/rentals/catalog")
    suspend fun getCatalog(): Response<ApiResponse<RentCatalogDto>>

    @GET("api/rentals")
    suspend fun getAll(): Response<ApiResponse<List<RentEntity>>>

    @POST("api/rentals")
    suspend fun create(@Body item: RentEntity): Response<ApiResponse<RentEntity>>

    @PUT("api/rentals/{id}")
    suspend fun update(@Path("id") id: String, @Body item: RentEntity): Response<ApiResponse<RentEntity>>

    @DELETE("api/rentals/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
