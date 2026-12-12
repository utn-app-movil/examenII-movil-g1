package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PayEntity

// Only the writable fields documented by Swagger are sent to the API.
data class PayRequest(
    val id: String, val name: String, val firstName: String,
    val lastName: String, val phone: String, val email: String,
    val address: String, val position: String, val grossSalary: Double,
    val extraHours: Double, val createdBy: String
)

data class PayRemoteRecord(
    val recordId: String, val id: String, val name: String,
    val firstName: String, val lastName: String, val phone: String,
    val email: String, val address: String, val position: String,
    val grossSalary: Double, val extraHours: Double,
    val deductions: Double, val netSalary: Double, val createdBy: String
) {
    fun toEntity() = PayEntity(
        recordId = recordId, id = id, name = name, firstName = firstName,
        lastName = lastName, phone = phone.toIntOrNull() ?: 0, email = email,
        address = address, baseSalary = grossSalary, overtimeHours = extraHours,
        deductions = deductions, netSalary = netSalary, createdBy = createdBy
    ).also { it.position = position }
}

fun PayEntity.toRequest() = PayRequest(
    id, name, firstName, lastName, phone.toString(), email, address,
    position, baseSalary, overtimeHours, createdBy
)
