package cr.ac.utn.examenI.data.remote.catalog

data class SinpeLimitDto(val code: String = "", val description: String = "", val amount: Double = 0.0)

data class SinCatalogDto(
    val banks: List<BankDto>? = null,
    val limits: List<SinpeLimitDto>? = null
)
