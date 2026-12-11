package cr.ac.utn.examenI.domain.model

data class WatModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val meterNumber: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val previousReading: Double = 0.0,
    val currentReading: Double = 0.0,
    val consumptionM3: Double = 0.0,
    val totalAmount: Double = 0.0,
    val readingDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "Medidor #$meterNumber - Consumo: ${consumptionM3}m³ (\$$totalAmount)".trim()
}
