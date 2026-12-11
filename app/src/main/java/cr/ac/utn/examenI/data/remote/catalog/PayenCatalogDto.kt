package cr.ac.utn.examenI.data.remote.catalog

data class InsurerDto(val code: String = "", val name: String = "")
data class BaseCoverageDto(val insurer: String = "", val minCoverage: Double = 0.0, val minPremium: Double = 0.0)

data class PayenCatalogDto(
    val insurers: List<InsurerDto>? = null,
    val baseCoverages: List<BaseCoverageDto>? = null
)
