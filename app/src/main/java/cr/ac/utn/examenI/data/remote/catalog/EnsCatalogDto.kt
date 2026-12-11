package cr.ac.utn.examenI.data.remote.catalog

data class CompanyDto(val code: String = "", val name: String = "")
data class InsuranceTypeDto(val id: String = "", val name: String = "", val minPremium: Double = 0.0)

data class EnsCatalogDto(
    val companies: List<CompanyDto>? = null,
    val insuranceTypes: List<InsuranceTypeDto>? = null
)
