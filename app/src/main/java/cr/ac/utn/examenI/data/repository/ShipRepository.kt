package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class ShipRepository(
    private val dao: ShipDao,
    private val catalogDao: MasterCatalogDao,
    private val api: ShipApiService
) : IBaseRepository<ShipEntity> {

    private val items = MutableStateFlow<List<ShipEntity>>(emptyList())

    private val containerCategory = "SHIP_CONTAINER_TYPES"
    private val productCategory = "SHIP_PRODUCTS"

    override fun getAllFlow(): Flow<List<ShipEntity>> = items

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()

            if (response.isSuccessful) {
                val catalog = response.body()?.data

                if (catalog != null) {
                    val containerTypes = catalog.containerTypes

                    if (containerTypes != null) {
                        catalogDao.clearCategory(containerCategory)

                        catalogDao.upsertAll(containerTypes.map {
                            MasterCatalogEntity(
                                code = "${containerCategory}_${it.id.ifEmpty { it.name }}",
                                category = containerCategory,
                                description = it.name
                            )
                        })
                    }

                    val products = catalog.transportProducts

                    if (products != null) {
                        catalogDao.clearCategory(productCategory)

                        catalogDao.upsertAll(products.map {
                            MasterCatalogEntity(
                                code = "${productCategory}_${it.id.ifEmpty { it.name }}",
                                category = productCategory,
                                description = it.name
                            )
                        })
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return catalogDao.getByCategory(containerCategory)
            .map { it.description }
    }

    suspend fun getProducts(): List<String> {
        return catalogDao.getByCategory(productCategory)
            .map { it.description }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()

            if (response.isSuccessful && response.body()?.data != null) {
                items.value = response.body()?.data ?: emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun getById(id: String): ShipEntity? {
        return try {
            val response = api.getAll()

            if (response.isSuccessful) {
                response.body()?.data?.find {
                    val item = it.toDomain()
                    item.recordId.ifEmpty { item.id } == id
                }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun existsContainer(
        containerNum: String,
        currentId: String?
    ): Boolean? {
        return try {
            val response = api.getAll()
            val list = response.body()?.data

            if (response.isSuccessful && list != null) {
                list.any {
                    val item = it.toDomain()
                    val recordId = item.recordId.ifEmpty { item.id }

                    item.containerNum.equals(containerNum, ignoreCase = true) &&
                            (currentId.isNullOrEmpty() || recordId != currentId)
                }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun save(
        item: ShipEntity,
        isNew: Boolean
    ): Boolean {
        return try {
            val response = if (isNew) {
                api.create(item.toRequest())
            } else {
                api.update(item.recordId, item.toRequest())
            }

            response.isSuccessful

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val response = api.delete(id)
            response.isSuccessful

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
