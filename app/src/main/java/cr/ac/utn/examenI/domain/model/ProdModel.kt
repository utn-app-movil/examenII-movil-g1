package cr.ac.utn.examenI.domain.model

data class ProdModel(
    val recordId: String = "",
    override val id: String = "",
    val orderNumber: String = "",
    val productName: String = "",
    val category: String = "",
    val quantity: Int = 0,
    val orderDate: String = "",
    val deliveryDate: String = ""
) : Identifier(id) {
    override val fullName: String
        get() = "Orden #$orderNumber - $productName"
}
