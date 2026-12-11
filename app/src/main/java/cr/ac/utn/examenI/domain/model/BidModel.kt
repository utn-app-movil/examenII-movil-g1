package cr.ac.utn.examenI.domain.model

data class BidModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val articleCode: String = "",
    val description: String = "",
    val bidAmount: Double = 0.0,
    val awarded: Boolean = false,
    val bidDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Art: $articleCode (\$$bidAmount)".trim()
}
