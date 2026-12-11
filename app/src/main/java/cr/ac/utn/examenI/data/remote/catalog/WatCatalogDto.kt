package cr.ac.utn.examenI.data.remote.catalog

import cr.ac.utn.examenI.data.remote.CantonDto
import cr.ac.utn.examenI.data.remote.DistrictDto
import cr.ac.utn.examenI.data.remote.ProvinceDto

data class M3RateDto(val province: String = "", val ratePerM3: Double = 0.0)

data class WatCatalogDto(
    val provinces: List<ProvinceDto>? = null,
    val cantons: List<CantonDto>? = null,
    val districts: List<DistrictDto>? = null,
    val m3Rates: List<M3RateDto>? = null
)
