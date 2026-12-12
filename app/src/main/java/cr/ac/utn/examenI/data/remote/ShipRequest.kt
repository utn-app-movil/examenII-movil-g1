package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.ShipEntity

data class ShipRequest(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val containerNum: String,
    val containerType: String,
    val temp: Double,
    val weight: Double,
    val product: String,
    val dateTime: String,
    val createdBy: String
)

fun ShipEntity.toRequest() = ShipRequest(
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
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
