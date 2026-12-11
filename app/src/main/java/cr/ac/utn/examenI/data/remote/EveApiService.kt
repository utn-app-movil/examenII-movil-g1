package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.EveEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface EveApiService {

    suspend fun getCatalog(): Response<ApiResponse<EveCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<EveEntity>>>

    suspend fun create( item: EveEntity): Response<ApiResponse<EveEntity>>

    suspend fun update( id: String,  item: EveEntity): Response<ApiResponse<EveEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
