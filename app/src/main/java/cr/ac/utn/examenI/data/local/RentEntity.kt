package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import cr.ac.utn.examenI.domain.model.RentModel

@Entity(tableName = "tbl_rentals")
data class RentEntity(
    @PrimaryKey
    @SerializedName("recordId")
    val recordId: String = "",

    @SerializedName("id")
    val id: String = "",

    @SerializedName("tenantName")
    val tenantName: String = "",

    @SerializedName("firstName")
    val firstName: String = "",

    @SerializedName("lastName")
    val lastName: String = "",

    @SerializedName("phone")
    val phone: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("address")
    val address: String = "",

    @SerializedName("province")
    val province: String = "",

    @SerializedName("canton")
    val canton: String = "",

    @SerializedName("district")
    val district: String = "",

    @SerializedName("propertyCode")
    val propertyCode: String = "",

    @SerializedName("monthlyRent")
    val monthlyRent: Double = 0.0,

    @SerializedName("deposit")
    val deposit: Double = 0.0,

    @SerializedName("startDate")
    val startDate: String = "",

    @SerializedName("endDate")
    val endDate: String = "",

    @SerializedName("createdBy")
    val createdBy: String = "",

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedBy")
    val updatedBy: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
) {
    fun toDomain() = RentModel(
        recordId = recordId,
        id = id,
        name = tenantName,
        firstName = firstName,
        lastName = lastName,
        phone = phone.filter { it.isDigit() }.toIntOrNull() ?: 0,
        email = email,
        address = address,
        propertyCode = propertyCode,
        province = province,
        canton = canton,
        district = district,
        monthlyRent = monthlyRent,
        deposit = deposit,
        startDate = startDate,
        endDate = endDate,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedBy = updatedBy,
        updatedAt = updatedAt
    )
}

fun RentModel.toEntity() = RentEntity(
    recordId = recordId,
    id = id,
    tenantName = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    province = province,
    canton = canton,
    district = district,
    propertyCode = propertyCode,
    monthlyRent = monthlyRent,
    deposit = deposit,
    startDate = startDate,
    endDate = endDate,
    createdBy = createdBy,
    createdAt = createdAt,
    updatedBy = updatedBy,
    updatedAt = updatedAt
)