package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.RecruCatalogDto
import retrofit2.Response
import retrofit2.http.*

data class RecruApplicationDto(
    val recordId: String? = null,
    val id: String,
    val applicantName: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val position: String,
    val academicDegree: String,
    val expYears: Int,
    val status: String?,
    val createdBy: String?,
    val createdAt: String? = null
)

data class RecruApplicationInput(
    val id: String,
    val applicantName: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val position: String,
    val academicDegree: String,
    val expYears: Int,
    val status: String,
    val createdBy: String
)

interface RecruApiService {
    @GET("api/recruitment/catalog")
    suspend fun getCatalog(): Response<ApiResponse<RecruCatalogDto>>

    @GET("api/recruitment")
    suspend fun getAll(): Response<ApiResponse<List<RecruApplicationDto>>>

    @GET("api/recruitment/{recordId}")
    suspend fun getById(@Path("recordId") recordId: String): Response<ApiResponse<RecruApplicationDto>>

    @POST("api/recruitment")
    suspend fun create(@Body item: RecruApplicationInput): Response<ApiResponse<RecruApplicationDto>>

    @PUT("api/recruitment/{recordId}")
    suspend fun update(@Path("recordId") recordId: String, @Body item: RecruApplicationInput): Response<ApiResponse<RecruApplicationDto>>

    @DELETE("api/recruitment/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<RecruApplicationDto>>
}
