package cr.ac.utn.examenI.domain.model

data class RecyModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val materialType: String = "",
    val weightKg: Double = 0.0,
    val pricePerKg: Double = 0.0,
    val totalPaid: Double = 0.0,
    val recycleDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$materialType (${weightKg}kg) - Pago: \$$totalPaid".trim()
}
