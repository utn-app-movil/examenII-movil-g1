package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.ShipEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface ShipApiService {

    suspend fun getCatalog(): Response<ApiResponse<ShipCatalogDto>>

    suspend fun getAll(): Response<ApiResponse<List<ShipEntity>>>

    suspend fun create(@Body item: ShipEntity): Response<ApiResponse<ShipEntity>>

    suspend fun update( id: String,  item: ShipEntity): Response<ApiResponse<ShipEntity>>

    suspend fun delete( id: String): Response<ApiResponse<Unit>>
}
