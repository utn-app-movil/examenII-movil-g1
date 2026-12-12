package cr.ac.utn.examenI.domain.model

data class RecruModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val positionApplied: String = "",
    val yearsExperience: Int = 0,
    val degree: String = "",
    val status: String = "",
    val interviewDate: String = "",
    val createdBy: String = "",
    val phoneNumber: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Position: $positionApplied ($status)".trim()
}
