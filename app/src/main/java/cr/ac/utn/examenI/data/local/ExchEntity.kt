package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.ExchModel

@Entity(tableName = "tbl_exchanges")
data class ExchEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val exchangeRate: Double = 0.0,
    val amountToExchange: Double = 0.0,
    val currencyType: String = "",
    val bank: String = "",
    val totalAmountToPay: Double = 0.0,
    val exchangeDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = ExchModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        exchangeRate = exchangeRate ?: 0.0,
        amountToExchange = amountToExchange ?: 0.0,
        currencyType = currencyType ?: "",
        bank = bank ?: "",
        totalAmountToPay = totalAmountToPay ?: 0.0,
        exchangeDateTime = exchangeDateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun ExchModel.toEntity() = ExchEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    exchangeRate = exchangeRate,
    amountToExchange = amountToExchange,
    currencyType = currencyType ?: "",
    bank = bank ?: "",
    totalAmountToPay = totalAmountToPay,
    exchangeDateTime = exchangeDateTime ?: "",
    createdBy = createdBy ?: ""
)
