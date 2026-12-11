package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.WatModel

@Entity(tableName = "tbl_water_readings")
data class WatEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val meterNumber: String = "",
    val previousReading: Double = 0.0,
    val currentReading: Double = 0.0,
    val readingDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = WatModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        meterNumber = meterNumber ?: "",
        previousReading = previousReading ?: 0.0,
        currentReading = currentReading ?: 0.0,
        readingDate = readingDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun WatModel.toEntity() = WatEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    meterNumber = meterNumber ?: "",
    previousReading = previousReading,
    currentReading = currentReading,
    readingDate = readingDate ?: "",
    createdBy = createdBy ?: ""
)
