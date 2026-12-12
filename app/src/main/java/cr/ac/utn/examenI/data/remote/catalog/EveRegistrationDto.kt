package cr.ac.utn.examenI.data.remote.catalog

import com.google.gson.annotations.SerializedName
import cr.ac.utn.examenI.data.local.EveEntity

/**
 * Data Transfer Object representing an event registration returned by the REST API.
 */
data class EveRegistrationDto(
    val recordId: String? = null,
    val id: String? = null,
    val name: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val institution: String? = null,
    val venue: String? = null,
    @SerializedName("seatNum")
    val seatNum: String? = null,
    val eventType: String? = null,
    @SerializedName("dateTime")
    val dateTime: String? = null,
    val createdBy: String? = null,
    val createdAt: String? = null,
    val updatedBy: String? = null,
    val updatedAt: String? = null
) {
    /**
     * Converts this remote DTO into a Room [EveEntity].
     */
    fun toEntity(
        province: String = "",
        canton: String = "",
        district: String = ""
    ): EveEntity {
        val resolvedRecordId = recordId?.takeIf { it.isNotBlank() } ?: id.orEmpty()
        return EveEntity(
            recordId = resolvedRecordId,
            id = id.orEmpty(),
            name = name.orEmpty(),
            firstName = firstName.orEmpty(),
            lastName = lastName.orEmpty(),
            phone = phone?.filter { it.isDigit() }?.toIntOrNull() ?: 0,
            email = email.orEmpty(),
            address = address.orEmpty(),
            institution = institution.orEmpty(),
            venue = venue.orEmpty(),
            seatNumber = seatNum.orEmpty(),
            eventType = eventType.orEmpty(),
            eventDateTime = dateTime.orEmpty(),
            province = province,
            canton = canton,
            district = district,
            createdBy = createdBy.orEmpty()
        )
    }
}

/**
 * Request payload sent to POST /api/events and PUT /api/events/{recordId}.
 */
data class EveRegistrationRequest(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val institution: String,
    val venue: String,
    val seatNum: String,
    val eventType: String,
    val dateTime: String,
    val createdBy: String
)

/**
 * Local representation of an event venue stored in Room's MasterCatalog table.
 */
data class EveVenueCatalogItem(
    val id: String,
    val name: String,
    val province: String,
    val canton: String,
    val district: String,
    val capacity: Int
)
