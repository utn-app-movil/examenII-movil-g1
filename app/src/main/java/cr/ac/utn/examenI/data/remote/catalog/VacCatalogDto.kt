package cr.ac.utn.examenI.data.remote.catalog

data class VaccineDto(val id: String = "", val name: String = "", val totalDoses: Int = 0)
data class BoosterIntervalDto(val vaccine: String = "", val months: Int = 0)

data class VacCatalogDto(
    val vaccines: List<VaccineDto>? = null,
    val boosterIntervals: List<BoosterIntervalDto>? = null
)
