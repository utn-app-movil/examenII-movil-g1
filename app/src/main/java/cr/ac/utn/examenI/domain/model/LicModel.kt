package cr.ac.utn.examenI.domain.model

data class LicModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val licenseTypes: String = "",
    val issueDate: String = "",
    val expirationDate: String = "",
    val points: Int = 0,
    val active: Boolean = true,
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Licencias: $licenseTypes".trim()
}
