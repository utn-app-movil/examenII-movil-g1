package cr.ac.utn.examenI.data.remote.catalog

import cr.ac.utn.examenI.data.remote.CantonDto
import cr.ac.utn.examenI.data.remote.DistrictDto
import cr.ac.utn.examenI.data.remote.ProvinceDto

data class VenueDto(val id: String = "", val name: String = "", val province: String = "", val canton: String = "", val district: String = "", val capacity: Int = 0)

data class EveCatalogDto(
    val provinces: List<ProvinceDto>? = null,
    val cantons: List<CantonDto>? = null,
    val districts: List<DistrictDto>? = null,
    val venues: List<VenueDto>? = null
)
