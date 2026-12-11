package cr.ac.utn.examenI.data.remote.catalog

data class ArticleDto(val code: String = "", val name: String = "", val basePrice: Double = 0.0)
data class MinimumIncrementDto(val articleCode: String = "", val minIncrement: Double = 0.0)

data class BidCatalogDto(
    val articles: List<ArticleDto>? = null,
    val minimumIncrements: List<MinimumIncrementDto>? = null
)
