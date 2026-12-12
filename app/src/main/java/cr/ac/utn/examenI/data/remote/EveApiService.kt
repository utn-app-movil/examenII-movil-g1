package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.EveCatalogDto
import cr.ac.utn.examenI.data.remote.catalog.EveRegistrationDto
import cr.ac.utn.examenI.data.remote.catalog.EveRegistrationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit service interface for Event Registration endpoints (/api/events).
 */
interface EveApiService {

    @GET("api/events/catalog")
    suspend fun getCatalog(): Response<ApiResponse<EveCatalogDto>>

    @GET("api/events")
    suspend fun getAll(): Response<ApiResponse<List<EveRegistrationDto>>>

    @GET("api/events/{recordId}")
    suspend fun getByRecordId(@Path("recordId") recordId: String): Response<ApiResponse<EveRegistrationDto>>

    @POST("api/events")
    suspend fun create(@Body item: EveRegistrationRequest): Response<ApiResponse<EveRegistrationDto>>

    @PUT("api/events/{recordId}")
    suspend fun update(
        @Path("recordId") recordId: String,
        @Body item: EveRegistrationRequest
    ): Response<ApiResponse<EveRegistrationDto>>

    @DELETE("api/events/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<EveRegistrationDto>>
}
