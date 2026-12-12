package cr.ac.utn.examenI.data.remote.catalog

data class AirportDto(
    val code: String = "",
    val name: String = "",
    val city: String = "",
    val country: String = ""
)

data class AirlineDto(
    val code: String = "",
    val name: String = ""
)

data class FliCatalogDto(
    val airports: List<AirportDto>? = null,
    val airlines: List<AirlineDto>? = null
)
