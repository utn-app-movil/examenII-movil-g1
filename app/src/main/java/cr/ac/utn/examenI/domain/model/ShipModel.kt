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
    val containerNum: String = "",
    val containerType: String = "",
    val temp: Double = 0.0,
    val weight: Double = 0.0,
    val product: String = "",
    val dateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {

    override val fullName: String
        get() = "$containerNum - $containerType ($product)".trim()
}

