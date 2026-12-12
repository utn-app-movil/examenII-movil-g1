package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.TrainEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface TrainApiService {

    @GET("api/trainings/catalog")
    suspend fun getCatalog(): Response<ApiResponse<TrainCatalogDto>>

    @GET("api/trainings")
    suspend fun getAll(): Response<ApiResponse<List<TrainEntity>>>

    @GET("api/trainings/{recordId}")
    suspend fun getById(@Path("recordId") id: String): Response<ApiResponse<TrainEntity>>

    @POST("api/trainings")
    suspend fun create(@Body item: TrainEntity): Response<ApiResponse<TrainEntity>>

    @PUT("api/trainings/{recordId}")
    suspend fun update(@Path("recordId") id: String,@Body  item: TrainEntity):
            Response<ApiResponse<TrainEntity>>

    @DELETE("api/trainings/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<TrainEntity>>
}
