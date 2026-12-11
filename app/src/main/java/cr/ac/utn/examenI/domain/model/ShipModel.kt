package cr.ac.utn.examenI.domain.model

data class ShipModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val trackingNumber: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val weightKg: Double = 0.0,
    val shippingCost: Double = 0.0,
    val status: String = "",
    val estimatedDelivery: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "Envío #$trackingNumber - $status ($province)".trim()
}
