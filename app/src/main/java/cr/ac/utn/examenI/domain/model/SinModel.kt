package cr.ac.utn.examenI.domain.model

data class SinModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val originPhone: String = "",
    val recipientPhone: String = "",
    val recipientName: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val dateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "Sinpe to $recipientName ($recipientPhone): \$$amount ($description)".trim()
}
