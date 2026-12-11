package cr.ac.utn.examenI.data.remote.catalog

data class TargetCompanyDto(val id: String = "", val name: String = "")

data class ProdCatalogDto(
    val targetCompanies: List<TargetCompanyDto>? = null
)
