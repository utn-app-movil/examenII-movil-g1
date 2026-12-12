
package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.VacEntity
import cr.ac.utn.examenI.data.remote.catalog.VacCatalogDto
import retrofit2.Response
import retrofit2.http.*

data class VacRequest(
    val id: String,
    val patientName: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val vaccineName: String,
    val appliedDoses: Int,
    val nextDoseDate: String?,
    val createdBy: String
)

interface VacApiService {

    @GET("api/vaccinations/catalog")
    suspend fun getCatalog(): Response<ApiResponse<VacCatalogDto>>

    @GET("api/vaccinations")
    suspend fun getAll(): Response<ApiResponse<List<VacEntity>>>

    @GET("api/vaccinations/{recordId}")
    suspend fun getById(
        @Path("recordId") id: String
    ): Response<ApiResponse<VacEntity>>

    @POST("api/vaccinations")
    suspend fun create(
        @Body item: VacRequest
    ): Response<ApiResponse<VacEntity>>

    @PUT("api/vaccinations/{recordId}")
    suspend fun update(
        @Path("recordId") id: String,
        @Body item: VacRequest
    ): Response<ApiResponse<VacEntity>>

    @DELETE("api/vaccinations/{recordId}")
    suspend fun delete(
        @Path("recordId") id: String
    ): Response<ApiResponse<VacEntity>>
}
