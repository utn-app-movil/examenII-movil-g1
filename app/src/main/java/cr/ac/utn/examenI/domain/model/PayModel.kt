package cr.ac.utn.examenI.domain.model

data class PayModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val position: String = "",
    val baseSalary: Double = 0.0,
    val overtimeHours: Double = 0.0,
    val deductions: Double = 0.0,
    val netSalary: Double = 0.0,
    val payPeriod: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Neto: ₡$netSalary".trim()
}
