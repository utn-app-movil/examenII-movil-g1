package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.SinModel

@Entity(tableName = "tbl_sinpe")
data class SinEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val targetPhone: Int = 0,
    val amount: Double = 0.0,
    val description: String = "",
    val bankSource: String = "",
    val transactionDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = SinModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        targetPhone = targetPhone ?: 0,
        amount = amount ?: 0.0,
        description = description ?: "",
        bankSource = bankSource ?: "",
        transactionDate = transactionDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun SinModel.toEntity() = SinEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    targetPhone = targetPhone,
    amount = amount,
    description = description ?: "",
    bankSource = bankSource ?: "",
    transactionDate = transactionDate ?: "",
    createdBy = createdBy ?: ""
)
