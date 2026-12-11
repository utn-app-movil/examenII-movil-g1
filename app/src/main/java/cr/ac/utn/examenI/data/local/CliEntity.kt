package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.CliModel

@Entity(tableName = "tbl_clients")
data class CliEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val companyName: String = "",
    val corporateId: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val services: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = CliModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        companyName = companyName ?: "",
        corporateId = corporateId ?: "",
        province = province ?: "",
        canton = canton ?: "",
        district = district ?: "",
        services = services ?: "",
        createdBy = createdBy ?: ""
    )
}

fun CliModel.toEntity() = CliEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    companyName = companyName ?: "",
    corporateId = corporateId ?: "",
    province = province ?: "",
    canton = canton ?: "",
    district = district ?: "",
    services = services ?: "",
    createdBy = createdBy ?: ""
)
