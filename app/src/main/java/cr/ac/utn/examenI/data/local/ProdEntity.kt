package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.ProdModel

@Entity(tableName = "tbl_product_orders")
data class ProdEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val orderNumber: String = "",
    val productName: String = "",
    val category: String = "",
    val quantity: Int = 0,
    val totalAmount: Double = 0.0,
    val status: String = "",
    val orderDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = ProdModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone ?: 0,
        email = email ?: "",
        address = address ?: "",
        orderNumber = orderNumber ?: "",
        productName = productName ?: "",
        category = category ?: "",
        quantity = quantity ?: 0,
        totalAmount = totalAmount ?: 0.0,
        status = status ?: "",
        orderDate = orderDate ?: "",
        createdBy = createdBy ?: ""
    )
}

fun ProdModel.toEntity() = ProdEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone,
    email = email ?: "",
    address = address ?: "",
    orderNumber = orderNumber ?: "",
    productName = productName ?: "",
    category = category ?: "",
    quantity = quantity,
    totalAmount = totalAmount,
    status = status ?: "",
    orderDate = orderDate ?: "",
    createdBy = createdBy ?: ""
)
