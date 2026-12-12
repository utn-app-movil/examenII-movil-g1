package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.PayenEntity

data class PayenRequestDto(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val policyNumber: String,
    val insurer: String,
    val premium: Double,
    val coverage: Double,
    val createdBy: String
)

fun PayenEntity.toRequest() = PayenRequestDto(
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    policyNumber = policyNumber,
    insurer = insurer,
    premium = premium,
    coverage = coverage,
    createdBy = createdBy
)