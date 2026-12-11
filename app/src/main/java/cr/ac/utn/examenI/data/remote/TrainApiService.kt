package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.TrainEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface TrainApiService {

    suspend fun getCatalog(): Response<ApiResponse<TrainCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<TrainEntity>>>

    suspend fun create( item: TrainEntity): Response<ApiResponse<TrainEntity>>

    suspend fun update( id: String,  item: TrainEntity): Response<ApiResponse<TrainEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
