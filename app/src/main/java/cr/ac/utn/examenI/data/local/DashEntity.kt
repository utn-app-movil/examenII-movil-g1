package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.DashModel

@Entity(tableName = "tbl_dashboard")
data class DashEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val contributionsTotal: Double = 0.0,
    val month: Int = 1,
    val year: Int = 2025,
    val createdBy: String = ""
) {
    fun toDomain() = DashModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        contributionsTotal = contributionsTotal,
        month = month,
        year = year,
        createdBy = createdBy
    )
}

fun DashModel.toEntity() = DashEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    contributionsTotal = contributionsTotal,
    month = month,
    year = year,
    createdBy = createdBy
)