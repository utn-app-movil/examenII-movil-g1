package cr.ac.utn.examenI.data.remote.catalog

data class PositionDto(val id: String = "", val name: String = "", val overtimeRate: Double = 0.0)
data class LegalDeductionDto(val code: String = "", val name: String = "", val percentage: Double = 0.0, val active: Boolean = false)

data class PayCatalogDto(
    val positions: List<PositionDto>? = null,
    val legalDeductions: List<LegalDeductionDto>? = null
)
