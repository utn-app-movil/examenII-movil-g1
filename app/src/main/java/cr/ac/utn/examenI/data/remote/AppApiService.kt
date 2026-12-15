package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.AppCatalogDto
import cr.ac.utn.examenI.domain.model.AppModel
import retrofit2.Response
import retrofit2.http.*

data class AppRecord(
    val recordId: String?,
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val doctorName: String,
    val specialty: String,
    val appointmentDateTime: String,
    val createdBy: String
) {
    fun toModel() = AppModel(
        recordId = recordId.orEmpty(), id = id, name = name, firstName = firstName,
        lastName = lastName, contactPhone = phone, email = email, address = address,
        doctorName = doctorName, specialty = specialty, appointmentDateTime = appointmentDateTime,
        createdBy = createdBy
    )
}

fun AppModel.toRecord(userId: String) = AppRecord(
    recordId = null, id = id, name = name, firstName = firstName, lastName = lastName,
    phone = contactPhone, email = email, address = address, doctorName = doctorName,
    specialty = specialty, appointmentDateTime = appointmentDateTime, createdBy = userId
)

interface AppApiService {
    @GET("api/appointments/catalog")
    suspend fun getCatalog(): Response<ApiResponse<AppCatalogDto>>

    @GET("api/appointments")
    suspend fun getAll(): Response<ApiResponse<List<AppRecord>>>

    @GET("api/appointments/{recordId}")
    suspend fun getById(@Path("recordId") id: String): Response<ApiResponse<AppRecord>>

    @POST("api/appointments")
    suspend fun create(@Body item: AppRecord): Response<ApiResponse<AppRecord>>

    @PUT("api/appointments/{recordId}")
    suspend fun update(@Path("recordId") id: String, @Body item: AppRecord): Response<ApiResponse<AppRecord>>

    @DELETE("api/appointments/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<AppRecord>>
}
