package cr.ac.utn.examenI.domain.model

data class AppModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    val contactPhone: String = "",
    override val email: String = "",
    override val address: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val appointmentDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, contactPhone.toIntOrNull() ?: 0, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Doctor: $doctorName ($specialty)".trim()
}
