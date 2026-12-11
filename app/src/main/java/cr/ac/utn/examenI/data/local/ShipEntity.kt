package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.ShipModel

@Entity(tableName = "tbl_shipping")
data class ShipEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val trackingNumber: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val weightKg: Double = 0.0,
    val shippingCost: Double = 0.0,
    val status: String = "",
    val estimatedDelivery: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = ShipModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        trackingNumber = trackingNumber ?: "",
        province = province ?: "",
        canton = canton ?: "",
        district = district ?: "",
        weightKg = weightKg ?: 0.0,
        shippingCost = shippingCost ?: 0.0,
        status = status ?: "",
        estimatedDelivery = estimatedDelivery ?: "",
        createdBy = createdBy ?: ""
    )
}

fun ShipModel.toEntity() = ShipEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    trackingNumber = trackingNumber ?: "",
    province = province ?: "",
    canton = canton ?: "",
    district = district ?: "",
    weightKg = weightKg,
    shippingCost = shippingCost,
    status = status ?: "",
    estimatedDelivery = estimatedDelivery ?: "",
    createdBy = createdBy ?: ""
)
