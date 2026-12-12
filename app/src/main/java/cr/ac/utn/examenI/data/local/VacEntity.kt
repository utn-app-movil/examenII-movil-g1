
package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import cr.ac.utn.examenI.domain.model.VacModel

@Entity(tableName = "tbl_vaccines")
data class VacEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",

    @SerializedName("patientName")
    val name: String = "",

    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val vaccineName: String = "",

    @SerializedName("appliedDoses")
    val doseNumber: Int = 1,

    val manufacturer: String = "",
    val batchNumber: String = "",
    val nextDoseDate: String = "",
    val applicationDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = VacModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        vaccineName = vaccineName ?: "",
        doseNumber = doseNumber ?: 1,
        manufacturer = manufacturer ?: "",
        batchNumber = batchNumber ?: "",
        nextDoseDate = nextDoseDate ?: "",
        applicationDate = applicationDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun VacModel.toEntity() = VacEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    vaccineName = vaccineName ?: "",
    doseNumber = doseNumber,
    manufacturer = manufacturer ?: "",
    batchNumber = batchNumber ?: "",
    nextDoseDate = nextDoseDate ?: "",
    applicationDate = applicationDate ?: "",
    createdBy = createdBy ?: ""
)
