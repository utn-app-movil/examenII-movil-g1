package cr.ac.utn.examenI.domain.model

/**
 * Domain model for an event registration, extending [Person] for OOP inheritance.
 */
data class EveModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val institution: String = "",
    val venue: String = "",
    val seatNumber: String = "",
    val eventType: String = "",
    val eventDateTime: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {

    override val fullName: String
        get() = "$name $firstName $lastName | $eventType - $venue ($seatNumber) | $eventDateTime".trim()
}
