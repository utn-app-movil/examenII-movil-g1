package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.BidEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import cr.ac.utn.examenI.util.BidConstants
import retrofit2.Response
import retrofit2.http.*

interface BidApiService {

    @GET(BidConstants.ENDPOINT_CATALOG)
    suspend fun getCatalog(): Response<ApiResponse<BidCatalogDto>>

    @GET(BidConstants.ENDPOINT_BIDS)
    suspend fun getAll(): Response<ApiResponse<List<BidEntity>>>

    @POST(BidConstants.ENDPOINT_BIDS)
    suspend fun create(@Body item: BidEntity): Response<ApiResponse<BidEntity>>

    @PUT(BidConstants.ENDPOINT_BID_BY_ID)
    suspend fun update(@Path(BidConstants.PATH_ID) id: String, @Body item: BidEntity): Response<ApiResponse<BidEntity>>

    @DELETE(BidConstants.ENDPOINT_BID_BY_ID)
    suspend fun delete(@Path(BidConstants.PATH_ID) id: String): Response<ApiResponse<Unit>>
}


