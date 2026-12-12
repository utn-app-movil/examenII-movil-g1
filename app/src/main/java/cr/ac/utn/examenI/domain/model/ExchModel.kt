package cr.ac.utn.examenI.domain.model

data class ExchModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    val phoneStr: String = "",
    override val email: String = "",
    override val address: String = "",
    val exchangeRate: Double = 0.0,
    val amountToExchange: Double = 0.0,
    val currencyType: String = "",
    val bank: String = "",
    val totalAmountToPay: Double = 0.0,
    val exchangeDateTime: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phoneStr.toIntOrNull() ?: 0, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Cambio: $currencyType \$$amountToExchange".trim()
}
