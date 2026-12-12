package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.InvModel
import com.google.gson.annotations.SerializedName
import com.google.gson.annotations.JsonAdapter
import cr.ac.utn.examenI.data.remote.PhoneAsStringAdapter
@Entity(tableName = "tbl_inventory")
data class InvEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    @JsonAdapter(PhoneAsStringAdapter::class)
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val productCode: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val supplier: String = "",
    val unitCost: Double = 0.0,
    @SerializedName(value = "dateTime", alternate = ["entryDateTime"])
    val entryDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = InvModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        productCode = productCode ?: "",
        productName = productName ?: "",
        quantity = quantity ?: 0,
        supplier = supplier ?: "",
        unitCost = unitCost ?: 0.0,
        entryDateTime = entryDateTime ?: "",
        createdBy = createdBy ?: ""
    )
}

fun InvModel.toEntity() = InvEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    productCode = productCode ?: "",
    productName = productName ?: "",
    quantity = quantity,
    supplier = supplier ?: "",
    unitCost = unitCost,
    entryDateTime = entryDateTime ?: "",
    createdBy = createdBy ?: ""
)
