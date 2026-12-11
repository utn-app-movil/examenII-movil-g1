package cr.ac.utn.examenI.data.remote.catalog

data class ChannelDto(val id: String = "", val name: String = "")
data class BudgetLimitDto(val channel: String = "", val maxBudget: Double = 0.0)

data class MarkCatalogDto(
    val channels: List<ChannelDto>? = null,
    val budgetLimits: List<BudgetLimitDto>? = null
)
