package cr.ac.utn.examenI.data.remote

data class MedRecordDto(
    val recordId: String = "", val id: String = "", val name: String = "",
    val firstName: String = "", val lastName: String = "", val phone: String = "",
    val email: String = "", val address: String = "", val medications: List<String> = emptyList(),
    val bloodPressure: String = "", val weight: Double = 0.0, val height: Double = 0.0,
    val oxygen: Double = 0.0, val dateTime: String = "", val createdBy: String = ""
)
