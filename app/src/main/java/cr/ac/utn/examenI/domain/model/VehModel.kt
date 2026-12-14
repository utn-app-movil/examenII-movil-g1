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
    val vehicleId: String = "",
    val rangeKm: Double = 0.0,
    val initialBattery: Double = 0.0,
    val finalBattery: Double = 0.0,
    val brand: String = "",
    val vehicleType: String = "",
    val chargeDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - $vehicleId ($brand)".trim()
}