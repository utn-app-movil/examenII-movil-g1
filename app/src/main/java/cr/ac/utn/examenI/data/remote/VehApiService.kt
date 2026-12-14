package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.VehEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface VehApiService {

    @GET("api/vehicles/catalog")
    suspend fun getCatalog(): Response<ApiResponse<VehCatalogDto>>

    @GET("api/vehicles")
    suspend fun getAll(): Response<ApiResponse<List<VehEntity>>>

    @GET("api/vehicles/{recordId}")
    suspend fun getById(@Path("recordId") id: String): Response<ApiResponse<VehEntity>>

    @POST("api/vehicles")
    suspend fun create(@Body item: VehEntity): Response<ApiResponse<VehEntity>>

    @PUT("api/vehicles/{recordId}")
    suspend fun update(@Path("recordId") id: String, @Body item: VehEntity): Response<ApiResponse<VehEntity>>

    @DELETE("api/vehicles/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<VehEntity>>
}
