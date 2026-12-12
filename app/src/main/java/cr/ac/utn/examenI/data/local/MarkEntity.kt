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
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val code: String = "",
    val campaignName: String = "",
    val budget: Double = 0.0,
    val actualExpense: Double = 0.0,
    val active: Boolean = true,
    val channel: String = "",
    val leader: String = "",
    val province: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = MarkModel(
        recordId = recordId, id = id, name = name, firstName = firstName, lastName = lastName,
        phone = phone.toIntOrNull() ?: 0, email = email, address = address,
        code = code, campaignName = campaignName, budget = budget,
        actualExpense = actualExpense, active = active, channel = channel,
        leader = leader, province = province, startDate = startDate,
        endDate = endDate, createdBy = createdBy
    )
}

fun MarkModel.toEntity() = MarkEntity(
    recordId = recordId, id = id, name = name, firstName = firstName, lastName = lastName,
    phone = if (phone > 0) phone.toString() else "", email = email, address = address,
    code = code, campaignName = campaignName, budget = budget,
    actualExpense = actualExpense, active = active, channel = channel,
    leader = leader, province = province, startDate = startDate,
    endDate = endDate, createdBy = createdBy
)