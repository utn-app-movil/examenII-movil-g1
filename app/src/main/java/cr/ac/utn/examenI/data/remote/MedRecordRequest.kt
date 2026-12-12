package cr.ac.utn.examenI.data.remote

data class MedRecordRequest(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val medications: List<String>,
    val bloodPressure: String,
    val weight: Double,
    val height: Double,
    val oxygen: Double,
    val dateTime: String,
    val createdBy: String
)
