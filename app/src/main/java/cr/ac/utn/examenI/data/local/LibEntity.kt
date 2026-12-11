package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.LibModel

@Entity(tableName = "tbl_books")
data class LibEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val reservedBooks: String = "",
    val branch: String = "",
    val reservationDateTime: String = "",
    val returnDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = LibModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        reservedBooks = reservedBooks ?: "",
        branch = branch ?: "",
        reservationDateTime = reservationDateTime ?: "",
        returnDateTime = returnDateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun LibModel.toEntity() = LibEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    reservedBooks = reservedBooks ?: "",
    branch = branch ?: "",
    reservationDateTime = reservationDateTime ?: "",
    returnDateTime = returnDateTime ?: "",
    createdBy = createdBy ?: ""
)
