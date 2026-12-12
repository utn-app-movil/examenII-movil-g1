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
    val originPhone: String = "",
    val email: String = "",
    val address: String = "",
    val recipientPhone: String = "",
    val recipientName: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val dateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = SinModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        originPhone = originPhone,
        email = email,
        address = address,
        recipientPhone = recipientPhone,
        recipientName = recipientName,
        amount = amount,
        description = description,
        dateTime = dateTime,
        createdBy = createdBy
    )
}

fun SinModel.toEntity() = SinEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    originPhone = originPhone,
    email = email,
    address = address,
    recipientPhone = recipientPhone,
    recipientName = recipientName,
    amount = amount,
    description = description,
    dateTime = dateTime,
    createdBy = createdBy
)
