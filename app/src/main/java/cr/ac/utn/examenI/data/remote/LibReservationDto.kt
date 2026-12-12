package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.LibEntity

const val LIB_BOOK_SEPARATOR = ", "

data class LibReservationDto(
    val recordId: String? = null,
    val id: String? = null,
    val name: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val reservedBooks: List<String>? = null,
    val branch: String? = null,
    val resDate: String? = null,
    val retDate: String? = null,
    val createdBy: String? = null
)

fun LibReservationDto.toEntity() = LibEntity(
    recordId = recordId?.takeIf { it.isNotBlank() } ?: id.orEmpty(),
    id = id.orEmpty(),
    name = name.orEmpty(),
    firstName = firstName.orEmpty(),
    lastName = lastName.orEmpty(),
    phone = phone?.filter { it.isDigit() }?.toIntOrNull() ?: 0,
    email = email.orEmpty(),
    address = address.orEmpty(),
    reservedBooks = reservedBooks.orEmpty().joinToString(LIB_BOOK_SEPARATOR),
    branch = branch.orEmpty(),
    reservationDateTime = resDate.orEmpty(),
    returnDateTime = retDate.orEmpty(),
    createdBy = createdBy.orEmpty()
)

fun LibEntity.toDto() = LibReservationDto(
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    reservedBooks = reservedBooks.split(LIB_BOOK_SEPARATOR).filter { it.isNotBlank() },
    branch = branch,
    resDate = reservationDateTime,
    retDate = returnDateTime,
    createdBy = createdBy
)