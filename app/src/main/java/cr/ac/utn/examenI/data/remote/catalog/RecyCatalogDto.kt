package cr.ac.utn.examenI.data.remote.catalog

data class RecyclableMaterialDto(val id: String = "", val name: String = "")
data class PointsPerKgDto(val material: String = "", val points: Int = 0)

data class RecyCatalogDto(
    val recyclableMaterials: List<RecyclableMaterialDto>? = null,
    val pointsPerKg: List<PointsPerKgDto>? = null
)
