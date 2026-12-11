package cr.ac.utn.examenI.domain.model

data class LibModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val reservedBooks: String = "",
    val branch: String = "",
    val reservationDateTime: String = "",
    val returnDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Libros: $reservedBooks ($branch)".trim()
}
