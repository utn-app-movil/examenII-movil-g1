package cr.ac.utn.examenI.domain.model

data class RentModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val propertyCode: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val monthlyRent: Double = 0.0,
    val deposit: Double = 0.0,
    val startDate: String = "",
    val endDate: String = "",
    val createdBy: String = "",
    val createdAt: String? = null,
    val updatedBy: String? = null,
    val updatedAt: String? = null
) : Person(id, name, firstName, lastName, phone, email, address) {

    override val fullName: String
        get() = "$name $firstName $lastName | $propertyCode - ₡$monthlyRent/mo ($province)".trim()
}