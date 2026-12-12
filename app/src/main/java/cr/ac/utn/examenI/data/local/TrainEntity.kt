package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.TrainModel

@Entity(tableName = "tbl_training")
data class TrainEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val courseName: String = "",
    val instructor: String = "",
    val hours: Int = 0,
    val grade: Double = 0.0,
    val approved: Boolean = false,
    val createdBy: String = ""
) {
    fun toDomain() = TrainModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        courseName = courseName,
        instructor = instructor,
        hours = hours,
        grade = grade,
        approved = approved,
        createdBy = createdBy
    )
}

fun TrainModel.toEntity() = TrainEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    courseName = courseName,
    instructor = instructor,
    hours = hours,
    grade = grade,
    approved = approved,
    createdBy = createdBy
)
