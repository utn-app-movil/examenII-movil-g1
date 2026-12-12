package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.PayenModel

@Entity(tableName = "tbl_policy_payments")
data class PayenEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val policyNumber: String = "",
    val insurer: String = "",
    val premium: Double = 0.0,
    val coverage: Double = 0.0,
    val createdBy: String = ""
) {
    fun toDomain() = PayenModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        policyNumber = policyNumber,
        insurer = insurer,
        premium = premium,
        coverage = coverage,
        createdBy = createdBy
    )
}

fun PayenModel.toEntity() = PayenEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    policyNumber = policyNumber,
    insurer = insurer,
    premium = premium,
    coverage = coverage,
    createdBy = createdBy
)