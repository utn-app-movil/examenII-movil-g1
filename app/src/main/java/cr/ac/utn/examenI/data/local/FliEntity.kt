package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.data.remote.dto.FliDto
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
        recordId = if (recordId.isNotEmpty()) recordId else id,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        address = address,
        originCountry = originCountry,
        destCountry = destCountry,
        airline = "",
        passengers = 1,
        flightNumber = flightNumber,
        flightDateTime = flightDateTime,
        createdBy = createdBy
    )

    fun toDto() = FliDto(
        recordId = if (recordId.isNotEmpty()) recordId else null,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toString(),
        email = email,
        address = address,
        flightNumber = flightNumber,
        origin = originCountry,
        destination = destCountry,
        airline = "",
        passengers = 1,
        dateTime = flightDateTime,
        createdBy = createdBy
    )
}

fun FliModel.toEntity() = FliEntity(
    recordId = if (recordId.isNotEmpty()) recordId else id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    originCountry = originCountry,
    destCountry = destCountry,
    flightNumber = flightNumber,
    flightDateTime = flightDateTime,
    createdBy = createdBy
)

fun FliModel.toDto() = FliDto(
    recordId = if (recordId.isNotEmpty()) recordId else null,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    flightNumber = flightNumber,
    origin = originCountry,
    destination = destCountry,
    airline = airline,
    passengers = passengers,
    dateTime = flightDateTime,
    createdBy = createdBy
)

fun FliDto.toEntity() = FliEntity(
    recordId = recordId ?: id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toIntOrNull() ?: 0,
    email = email,
    address = address,
    originCountry = origin,
    destCountry = destination,
    flightNumber = flightNumber,
    flightDateTime = dateTime,
    createdBy = createdBy
)

fun FliDto.toDomain() = FliModel(
    recordId = recordId ?: id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toIntOrNull() ?: 0,
    email = email,
    address = address,
    originCountry = origin,
    destCountry = destination,
    airline = airline,
    passengers = passengers,
    flightNumber = flightNumber,
    flightDateTime = dateTime,
    createdBy = createdBy
)
