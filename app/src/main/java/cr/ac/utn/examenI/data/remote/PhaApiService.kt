package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PhaEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PhaApiService {

    suspend fun getCatalog(): Response<ApiResponse<PhaCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<PhaEntity>>>

    suspend fun create( item: PhaEntity): Response<ApiResponse<PhaEntity>>

    suspend fun update( id: String,  item: PhaEntity): Response<ApiResponse<PhaEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
