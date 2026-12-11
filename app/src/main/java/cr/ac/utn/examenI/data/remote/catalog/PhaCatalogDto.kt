package cr.ac.utn.examenI.data.remote.catalog

data class MedicationTypeDto(val id: String = "", val name: String = "", val checkBox: String = "")

data class PhaCatalogDto(
    val medicationTypes: List<MedicationTypeDto>? = null
)
