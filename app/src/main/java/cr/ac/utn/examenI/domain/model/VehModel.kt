package cr.ac.utn.examenI.domain.model

data class VehModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val plateNumber: String = "",
    val model: String = "",
    val batteryCapacityKwh: Double = 0.0,
    val rangeKm: Int = 0,
    val status: String = "",
    val lastMaintenanceDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "Placa: $plateNumber - Modelo: $model ($status)".trim()
}
