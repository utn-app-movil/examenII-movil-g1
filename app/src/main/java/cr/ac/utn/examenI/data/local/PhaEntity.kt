package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import cr.ac.utn.examenI.domain.model.PhaModel

@Entity(tableName = "tbl_pharmacy_sales")
@TypeConverters(PhaConverters::class)
data class PhaEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val medicationTypes: List<String> = emptyList(),
    val totalAmount: Double = 0.0,
    val dateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = PhaModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        medicationTypes = medicationTypes,
        totalAmount = totalAmount,
        dateTime = dateTime,
        createdBy = createdBy
    )
}

fun PhaModel.toEntity() = PhaEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    medicationTypes = medicationTypes,
    totalAmount = totalAmount,
    dateTime = dateTime,
    createdBy = createdBy
)
