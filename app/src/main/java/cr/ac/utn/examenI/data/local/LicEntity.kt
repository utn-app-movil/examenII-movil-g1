package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.LicModel

@Entity(tableName = "tbl_licenses")
data class LicEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val licenseTypes: String = "",
    val issueDate: String = "",
    val expirationDate: String = "",
    val points: Int = 0,
    val active: Boolean = true,
    val createdBy: String = ""
) {
    fun toDomain() = LicModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        licenseTypes = licenseTypes ?: "",
        issueDate = issueDate ?: "",
        expirationDate = expirationDate ?: "",
        points = points ?: 0,
        active = active ?: true,
        createdBy = createdBy ?: ""
    )
}

fun LicModel.toEntity() = LicEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    licenseTypes = licenseTypes ?: "",
    issueDate = issueDate ?: "",
    expirationDate = expirationDate ?: "",
    points = points,
    active = active,
    createdBy = createdBy ?: ""
)
