package cr.ac.utn.examenI.domain.model

data class CliModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val companyName: String = "",
    val corporateId: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val services: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = if (companyName.isNotEmpty()) "$companyName ($name $firstName)" else "$name $firstName $lastName"
}
