package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.FliModel

@Entity(tableName = "tbl_flights")
data class FliEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val originCountry: String = "",
    val destCountry: String = "",
    val flightNumber: String = "",
    val flightDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = FliModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        originCountry = originCountry ?: "",
        destCountry = destCountry ?: "",
        flightNumber = flightNumber ?: "",
        flightDateTime = flightDateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun FliModel.toEntity() = FliEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    originCountry = originCountry ?: "",
    destCountry = destCountry ?: "",
    flightNumber = flightNumber ?: "",
    flightDateTime = flightDateTime ?: "",
    createdBy = createdBy ?: ""
)
