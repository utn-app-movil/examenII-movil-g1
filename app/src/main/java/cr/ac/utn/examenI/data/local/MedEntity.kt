package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.MedModel

@Entity(tableName = "tbl_medications")
data class MedEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val doctor: String = "",
    val medications: String = "",
    val instructions: String = "",
    val prescriptionDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = MedModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        doctor = doctor ?: "",
        medications = medications ?: "",
        instructions = instructions ?: "",
        prescriptionDate = prescriptionDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun MedModel.toEntity() = MedEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    doctor = doctor ?: "",
    medications = medications ?: "",
    instructions = instructions ?: "",
    prescriptionDate = prescriptionDate ?: "",
    createdBy = createdBy ?: ""
)
