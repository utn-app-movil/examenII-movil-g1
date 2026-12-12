package cr.ac.utn.examenI.domain.model

data class FliModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val originCountry: String = "",
    val destCountry: String = "",
    val airline: String = "",
    val passengers: Int = 1,
    val flightNumber: String = "",
    val flightDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Vuelo: $flightNumber ($originCountry -> $destCountry)".trim()
}
