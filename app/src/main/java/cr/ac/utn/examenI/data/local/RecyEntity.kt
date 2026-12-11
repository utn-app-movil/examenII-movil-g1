package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.RecyModel

@Entity(tableName = "tbl_recycling")
data class RecyEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val materialType: String = "",
    val weightKg: Double = 0.0,
    val pricePerKg: Double = 0.0,
    val totalPaid: Double = 0.0,
    val recycleDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = RecyModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        materialType = materialType ?: "",
        weightKg = weightKg ?: 0.0,
        pricePerKg = pricePerKg ?: 0.0,
        totalPaid = totalPaid ?: 0.0,
        recycleDate = recycleDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun RecyModel.toEntity() = RecyEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    materialType = materialType ?: "",
    weightKg = weightKg,
    pricePerKg = pricePerKg,
    totalPaid = totalPaid,
    recycleDate = recycleDate ?: "",
    createdBy = createdBy ?: ""
)
