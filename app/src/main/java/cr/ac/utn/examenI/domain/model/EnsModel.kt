package cr.ac.utn.examenI.domain.model

data class EnsModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val policyNum: String = "",
    val company: String = "",
    val insuranceType: String = "",
    val premium: Double = 0.0,
    val startDate: String = "",
    val expirationDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Póliza: $policyNum ($company)".trim()
}
