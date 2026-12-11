package cr.ac.utn.examenI.domain.model

data class ProdModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val orderNumber: String = "",
    val productName: String = "",
    val category: String = "",
    val quantity: Int = 0,
    val totalAmount: Double = 0.0,
    val status: String = "",
    val orderDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "Orden #$orderNumber - $productName (\$$totalAmount)".trim()
}
