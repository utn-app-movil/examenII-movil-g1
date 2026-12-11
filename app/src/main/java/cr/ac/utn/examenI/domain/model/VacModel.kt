package cr.ac.utn.examenI.domain.model

data class VacModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val vaccineName: String = "",
    val doseNumber: Int = 1,
    val manufacturer: String = "",
    val batchNumber: String = "",
    val nextDoseDate: String = "",
    val applicationDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName - Vacuna: $vaccineName (Dosis #$doseNumber)".trim()
}
