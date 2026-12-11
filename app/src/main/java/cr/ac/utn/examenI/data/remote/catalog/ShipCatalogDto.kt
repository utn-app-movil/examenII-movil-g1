package cr.ac.utn.examenI.data.remote.catalog

data class ContainerTypeDto(val id: String = "", val name: String = "", val refrigerated: Boolean = false, val minTemp: Int = 0, val maxTemp: Int = 0, val maxWeightKg: Int = 0)
data class TransportProductDto(val id: String = "", val name: String = "", val requiresRefrigeration: Boolean = false)

data class ShipCatalogDto(
    val containerTypes: List<ContainerTypeDto>? = null,
    val transportProducts: List<TransportProductDto>? = null
)
