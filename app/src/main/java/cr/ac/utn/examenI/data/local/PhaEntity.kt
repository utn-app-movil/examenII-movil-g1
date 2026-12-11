package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.PhaModel

@Entity(tableName = "tbl_pharmacy_sales")
data class PhaEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val medicineCode: String = "",
    val medicineName: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val totalPrice: Double = 0.0,
    val saleDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = PhaModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        medicineCode = medicineCode ?: "",
        medicineName = medicineName ?: "",
        quantity = quantity ?: 0,
        unitPrice = unitPrice ?: 0.0,
        totalPrice = totalPrice ?: 0.0,
        saleDateTime = saleDateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun PhaModel.toEntity() = PhaEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    medicineCode = medicineCode ?: "",
    medicineName = medicineName ?: "",
    quantity = quantity,
    unitPrice = unitPrice,
    totalPrice = totalPrice,
    saleDateTime = saleDateTime ?: "",
    createdBy = createdBy ?: ""
)
