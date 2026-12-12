package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.PayModel

@Entity(tableName = "tbl_payroll")
data class PayEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val baseSalary: Double = 0.0,
    val overtimeHours: Double = 0.0,
    val deductions: Double = 0.0,
    val netSalary: Double = 0.0,
    val payPeriod: String = "",
    val createdBy: String = ""
) {
    @Ignore
    var position: String = ""

    fun toDomain() = PayModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        position = position,
        baseSalary = baseSalary ?: 0.0,
        overtimeHours = overtimeHours ?: 0.0,
        deductions = deductions ?: 0.0,
        netSalary = netSalary ?: 0.0,
        payPeriod = payPeriod ?: "",
        createdBy = createdBy ?: ""
    )
}

fun PayModel.toEntity() = PayEntity(
    recordId = recordId,
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    baseSalary = baseSalary,
    overtimeHours = overtimeHours,
    deductions = deductions,
    netSalary = netSalary,
    payPeriod = payPeriod ?: "",
    createdBy = createdBy ?: ""
).also { it.position = position }
