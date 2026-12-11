package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.EnsModel

@Entity(tableName = "tbl_insurance_policies")
data class EnsEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val policyNum: String = "",
    val company: String = "",
    val insuranceType: String = "",
    val premium: Double = 0.0,
    val startDate: String = "",
    val expirationDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = EnsModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        policyNum = policyNum ?: "",
        company = company ?: "",
        insuranceType = insuranceType ?: "",
        premium = premium ?: 0.0,
        startDate = startDate ?: "",
        expirationDate = expirationDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun EnsModel.toEntity() = EnsEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    policyNum = policyNum ?: "",
    company = company ?: "",
    insuranceType = insuranceType ?: "",
    premium = premium,
    startDate = startDate ?: "",
    expirationDate = expirationDate ?: "",
    createdBy = createdBy ?: ""
)
