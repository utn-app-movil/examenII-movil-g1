package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.VehModel

@Entity(tableName = "tbl_vehicles")
data class VehEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val vehicleId: String = "",
    val rangeKm: Double = 0.0,
    val initialBattery: Double = 0.0,
    val finalBattery: Double = 0.0,
    val brand: String = "",
    val vehicleType: String = "",
    val chargeDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = VehModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        vehicleId = vehicleId,
        rangeKm = rangeKm,
        initialBattery = initialBattery,
        finalBattery = finalBattery,
        brand = brand,
        vehicleType = vehicleType,
        chargeDate = chargeDate,
        createdBy = createdBy
    )
}

fun VehModel.toEntity() = VehEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    vehicleId = vehicleId,
    rangeKm = rangeKm,
    initialBattery = initialBattery,
    finalBattery = finalBattery,
    brand = brand,
    vehicleType = vehicleType,
    chargeDate = chargeDate,
    createdBy = createdBy
)