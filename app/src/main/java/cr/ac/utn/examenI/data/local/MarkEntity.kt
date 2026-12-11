package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.MarkModel

@Entity(tableName = "tbl_marketing")
data class MarkEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val campaignName: String = "",
    val targetAudience: String = "",
    val budget: Double = 0.0,
    val channel: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = MarkModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        campaignName = campaignName ?: "",
        targetAudience = targetAudience ?: "",
        budget = budget ?: 0.0,
        channel = channel ?: "",
        startDate = startDate ?: "",
        endDate = endDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun MarkModel.toEntity() = MarkEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    campaignName = campaignName ?: "",
    targetAudience = targetAudience ?: "",
    budget = budget,
    channel = channel ?: "",
    startDate = startDate ?: "",
    endDate = endDate ?: "",
    createdBy = createdBy ?: ""
)
