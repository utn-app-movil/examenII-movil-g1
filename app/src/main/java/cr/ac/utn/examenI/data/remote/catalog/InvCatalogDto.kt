package cr.ac.utn.examenI.data.remote.catalog

data class SupplierDto(val id: String = "", val name: String = "")

data class InvCatalogDto(
    val suppliers: List<SupplierDto>? = null
)
