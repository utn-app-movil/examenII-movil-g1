package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.LibCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface LibApiService {
    @GET("api/books/catalog")
    suspend fun getCatalog(): Response<ApiResponse<LibCatalogDto>>

    @GET("api/books")
    suspend fun getAll(): Response<ApiResponse<List<LibReservationDto>>>

    @GET("api/books/{recordId}")
    suspend fun getById(@Path("recordId") recordId: String): Response<ApiResponse<LibReservationDto>>

    @POST("api/books")
    suspend fun create(@Body body: LibReservationDto): Response<ApiResponse<LibReservationDto>>

    @PUT("api/books/{recordId}")
    suspend fun update(
        @Path("recordId") recordId: String,
        @Body body: LibReservationDto
    ): Response<ApiResponse<LibReservationDto>>

    @DELETE("api/books/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<Any>>
}