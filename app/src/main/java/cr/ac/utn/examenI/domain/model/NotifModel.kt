package cr.ac.utn.examenI.domain.model

data class NotifModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val title: String = "",
    val message: String = "",
    val channel: String = "",
    val priority: String = "",
    val read: Boolean = false,
    val sentDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "[$priority] $title - $name $firstName".trim()
}
