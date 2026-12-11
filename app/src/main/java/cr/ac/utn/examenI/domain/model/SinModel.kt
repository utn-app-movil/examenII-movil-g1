package cr.ac.utn.examenI.domain.model

data class SinModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val targetPhone: Int = 0,
    val amount: Double = 0.0,
    val description: String = "",
    val bankSource: String = "",
    val transactionDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "Sinpe a $targetPhone: \$$amount ($description)".trim()
}
