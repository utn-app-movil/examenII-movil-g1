package cr.ac.utn.examenI.data.remote.catalog

import com.google.gson.annotations.SerializedName
import cr.ac.utn.examenI.data.remote.CantonDto
import cr.ac.utn.examenI.data.remote.DistrictDto
import cr.ac.utn.examenI.data.remote.ProvinceDto

data class RentPropertyDto(
    @SerializedName("code") val code: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("province") val province: String = "",
    @SerializedName("canton") val canton: String = "",
    @SerializedName("district") val district: String = "",
    @SerializedName("type") val type: String = ""
) {
    fun toDisplayLabel(): String = "$code - $name ($type)"
}

data class RentCatalogDto(
    @SerializedName("provinces") val provinces: List<ProvinceDto> = emptyList(),
    @SerializedName("cantons") val cantons: List<CantonDto> = emptyList(),
    @SerializedName("districts") val districts: List<DistrictDto> = emptyList(),
    @SerializedName("properties") val properties: List<RentPropertyDto> = emptyList()
)