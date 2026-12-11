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
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val plateNumber: String = "",
    val model: String = "",
    val batteryCapacityKwh: Double = 0.0,
    val rangeKm: Int = 0,
    val status: String = "",
    val lastMaintenanceDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = VehModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        plateNumber = plateNumber ?: "",
        model = model ?: "",
        batteryCapacityKwh = batteryCapacityKwh,
        rangeKm = rangeKm,
        status = status ?: "",
        lastMaintenanceDate = lastMaintenanceDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun VehModel.toEntity() = VehEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    plateNumber = plateNumber ?: "",
    model = model ?: "",
    batteryCapacityKwh = batteryCapacityKwh,
    rangeKm = rangeKm,
    status = status ?: "",
    lastMaintenanceDate = lastMaintenanceDate ?: "",
    createdBy = createdBy ?: ""
)
