package cr.ac.utn.examenI.domain.model

data class DashModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val contributionsTotal: Double = 0.0,
    val month: Int = 1,
    val year: Int = 2025,
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Total: \$$contributionsTotal ($month/$year)".trim()
}
