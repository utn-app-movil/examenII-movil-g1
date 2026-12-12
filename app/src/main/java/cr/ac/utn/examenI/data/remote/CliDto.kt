package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.CliEntity

data class CliDto(
    val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val companyName: String = "",
    val corporateId: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val services: List<String> = emptyList(),
    val createdBy: String? = null,
    val createdAt: String? = null,
    val updatedBy: String? = null,
    val updatedAt: String? = null
) {
    fun toEntity() = CliEntity(
        recordId = recordId.ifEmpty { id },
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        companyName = companyName,
        corporateId = corporateId,
        province = province,
        canton = canton,
        district = district,
        services = services.joinToString(", "),
        createdBy = createdBy ?: ""
    )
}

data class CliRequestDto(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val companyName: String,
    val corporateId: String,
    val province: String,
    val canton: String,
    val district: String,
    val services: List<String>,
    val createdBy: String
)

fun CliEntity.toRequestDto(loggedUserId: String) = CliRequestDto(
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString().padStart(8, '0') else "",
    email = email,
    address = address,
    companyName = companyName,
    corporateId = corporateId,
    province = province,
    canton = canton,
    district = district,
    services = services.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    createdBy = loggedUserId
)
