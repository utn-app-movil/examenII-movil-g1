package cr.ac.utn.examenI.data.remote.catalog

data class ContributionTypeDto(val id: String = "", val name: String = "")
data class FiscalYearDto(val year: Int = 0, val active: Boolean = false)

data class DashCatalogDto(
    val contributionTypes: List<ContributionTypeDto>? = null,
    val fiscalYears: List<FiscalYearDto>? = null
)
