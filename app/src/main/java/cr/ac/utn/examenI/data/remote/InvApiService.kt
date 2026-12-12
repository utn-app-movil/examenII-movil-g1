package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.InvEntity
import cr.ac.utn.examenI.data.remote.catalog.InvCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface InvApiService {

    @GET("api/inventory/catalog")
    suspend fun getCatalog(): Response<ApiResponse<InvCatalogDto>>

    @GET("api/inventory")
    suspend fun getAll(): Response<ApiResponse<List<InvEntity>>>

    @POST("api/inventory")
    suspend fun create(@Body item: InvEntity): Response<ApiResponse<InvEntity>>

    @PUT("api/inventory/{id}")
    suspend fun update(@Path("id") id: String, @Body item: InvEntity): Response<ApiResponse<InvEntity>>

    @DELETE("api/inventory/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}