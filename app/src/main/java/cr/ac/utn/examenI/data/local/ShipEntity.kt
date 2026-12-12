package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.ShipModel

@Entity(tableName = "tbl_shipping")
data class ShipEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val containerNum: String = "",
    val containerType: String = "",
    val temp: Double = 0.0,
    val weight: Double = 0.0,
    val product: String = "",
    val dateTime: String = "",
    val createdBy: String = ""
) {

    fun toDomain() = ShipModel(
        recordId = recordId ?: "",
        id = id ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        containerNum = containerNum ?: "",
        containerType = containerType ?: "",
        temp = temp ?: 0.0,
        weight = weight ?: 0.0,
        product = product ?: "",
        dateTime = dateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun ShipModel.toEntity() = ShipEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    containerNum = containerNum,
    containerType = containerType,
    temp = temp,
    weight = weight,
    product = product,
    dateTime = dateTime,
    createdBy = createdBy
)
