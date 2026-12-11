package cr.ac.utn.examenI.domain.model

data class InvModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val productCode: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val supplier: String = "",
    val unitCost: Double = 0.0,
    val entryDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$productName ($productCode) - Cant: $quantity ($supplier)".trim()
}
