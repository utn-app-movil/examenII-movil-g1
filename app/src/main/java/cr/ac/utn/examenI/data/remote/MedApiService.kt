package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.MedEntity
import cr.ac.utn.examenI.data.remote.catalog.MedCatalogDto
import retrofit2.Response
import retrofit2.http.*

interface MedApiService {
    @GET("api/prescriptions/catalog") suspend fun getCatalog(): Response<ApiResponse<MedCatalogDto>>
    @GET("api/prescriptions") suspend fun getAll(): Response<ApiResponse<List<MedEntity>>>
    @GET("api/prescriptions") suspend fun getRecords(): Response<ApiResponse<List<MedRecordDto>>>
    @POST("api/prescriptions") suspend fun create(@Body item: MedEntity): Response<ApiResponse<MedEntity>>
    @PUT("api/prescriptions/{id}") suspend fun update(@Path("id") id: String, @Body item: MedEntity): Response<ApiResponse<MedEntity>>
    @DELETE("api/prescriptions/{id}") suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
