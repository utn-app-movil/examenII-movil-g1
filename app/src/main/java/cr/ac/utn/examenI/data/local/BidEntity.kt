package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.BidModel

@Entity(tableName = "tbl_bids")
data class BidEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val articleCode: String = "",
    val description: String = "",
    val bidAmount: Double = 0.0,
    val awarded: Boolean = false,
    val bidDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = BidModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        articleCode = articleCode ?: "",
        description = description ?: "",
        bidAmount = bidAmount ?: 0.0,
        awarded = awarded ?: false,
        bidDateTime = bidDateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun BidModel.toEntity() = BidEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    articleCode = articleCode ?: "",
    description = description ?: "",
    bidAmount = bidAmount,
    awarded = awarded,
    bidDateTime = bidDateTime ?: "",
    createdBy = createdBy ?: ""
)
