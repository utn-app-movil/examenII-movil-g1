package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.RentModel

@Entity(tableName = "tbl_rentals")
data class RentEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val propertyAddress: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val monthlyRent: Double = 0.0,
    val deposit: Double = 0.0,
    val contractMonths: Int = 0,
    val startDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = RentModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        propertyAddress = propertyAddress ?: "",
        province = province ?: "",
        canton = canton ?: "",
        district = district ?: "",
        monthlyRent = monthlyRent ?: 0.0,
        deposit = deposit ?: 0.0,
        contractMonths = contractMonths ?: 0,
        startDate = startDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun RentModel.toEntity() = RentEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    propertyAddress = propertyAddress ?: "",
    province = province ?: "",
    canton = canton ?: "",
    district = district ?: "",
    monthlyRent = monthlyRent,
    deposit = deposit,
    contractMonths = contractMonths,
    startDate = startDate ?: "",
    createdBy = createdBy ?: ""
)
