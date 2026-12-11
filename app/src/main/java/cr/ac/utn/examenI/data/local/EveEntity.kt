package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.EveModel

@Entity(tableName = "tbl_events")
data class EveEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val institution: String = "",
    val venue: String = "",
    val seatNumber: String = "",
    val eventType: String = "",
    val eventDateTime: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = EveModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        institution = institution ?: "",
        venue = venue ?: "",
        seatNumber = seatNumber ?: "",
        eventType = eventType ?: "",
        eventDateTime = eventDateTime ?: "",
        province = province ?: "",
        canton = canton ?: "",
        district = district ?: "",
        createdBy = createdBy ?: ""
    )
}

fun EveModel.toEntity() = EveEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    institution = institution ?: "",
    venue = venue ?: "",
    seatNumber = seatNumber ?: "",
    eventType = eventType ?: "",
    eventDateTime = eventDateTime ?: "",
    province = province ?: "",
    canton = canton ?: "",
    district = district ?: "",
    createdBy = createdBy ?: ""
)
