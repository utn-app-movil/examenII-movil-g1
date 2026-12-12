package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.ShipEntity
import cr.ac.utn.examenI.data.remote.catalog.ShipCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ShipApiService {

    @GET("api/shipments/catalog")
    suspend fun getCatalog(): Response<ApiResponse<ShipCatalogDto>>

    @GET("api/shipments")
    suspend fun getAll(): Response<ApiResponse<List<ShipEntity>>>

    @POST("api/shipments")
    suspend fun create(
        @Body item: ShipRequest
    ): Response<ApiResponse<ShipEntity>>

    @PUT("api/shipments/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Body item: ShipRequest
    ): Response<ApiResponse<ShipEntity>>

    @DELETE("api/shipments/{id}")
    suspend fun delete(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}
