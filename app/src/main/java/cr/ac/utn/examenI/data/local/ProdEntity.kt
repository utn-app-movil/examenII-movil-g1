package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.ProdModel

@Entity(tableName = "tbl_product_orders")
data class ProdEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val orderNumber: String = "",
    val productName: String = "",
    val category: String = "",
    val quantity: Int = 0,
    val orderDate: String = "",
    val deliveryDate: String = ""
) {
    fun toDomain() = ProdModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        orderNumber = orderNumber ?: "",
        productName = productName ?: "",
        category = category ?: "",
        quantity = quantity ?: 0,
        orderDate = orderDate ?: "",
        deliveryDate = deliveryDate ?: ""
    )
}

fun ProdModel.toEntity() = ProdEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    orderNumber = orderNumber ?: "",
    productName = productName ?: "",
    category = category ?: "",
    quantity = quantity,
    orderDate = orderDate ?: "",
    deliveryDate = deliveryDate ?: ""
)
