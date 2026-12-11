package cr.ac.utn.examenI.data.remote.catalog

import cr.ac.utn.examenI.data.remote.CantonDto
import cr.ac.utn.examenI.data.remote.DistrictDto
import cr.ac.utn.examenI.data.remote.ProvinceDto

data class ServiceDto(val id: String = "", val name: String = "", val checkBox: String = "")

data class CliCatalogDto(
    val provinces: List<ProvinceDto>? = null,
    val cantons: List<CantonDto>? = null,
    val districts: List<DistrictDto>? = null,
    val services: List<ServiceDto>? = null
)
