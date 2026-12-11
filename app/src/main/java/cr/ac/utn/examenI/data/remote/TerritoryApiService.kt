package cr.ac.utn.examenI.data.remote

import retrofit2.Response
import retrofit2.http.GET

data class DistrictDto(
    val id: String = "",
    val name: String = "",
    val cantonId: String? = null
)

data class CantonDto(
    val id: String = "",
    val name: String = "",
    val provinceId: String? = null,
    val districts: List<DistrictDto>? = null
)

data class ProvinceDto(
    val id: String = "",
    val name: String = "",
    val cantons: List<CantonDto>? = null
)

interface TerritoryApiService {
    @GET("api/territory/hierarchy")
    suspend fun getTerritoryHierarchy(): Response<ApiResponse<List<ProvinceDto>>>
}
