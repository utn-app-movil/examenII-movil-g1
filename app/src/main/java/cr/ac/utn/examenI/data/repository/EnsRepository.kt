package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow
import com.google.gson.JsonParser

class EnsRepository(
    private val dao: EnsDao,
    private val catalogDao: EnsCatalogDao,
    private val api: EnsApiService
) : IBaseRepository<EnsEntity> {

    var errorMessage: String = ""
        private set

    override fun getAllFlow(): Flow<List<EnsEntity>> =
        dao.getAllFlow()

    override suspend fun getById(id: String): EnsEntity? =
        dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {

        try {

            val response = api.getCatalog()
            val catalog = response.body()?.data

            if (response.isSuccessful && catalog != null) {

                val companies = catalog.companies ?: emptyList()
                val insuranceTypes = catalog.insuranceTypes ?: emptyList()

                catalogDao.upsertCompanies(companies.map {
                    EnsCompanyEntity(
                        code = it.code,
                        name = it.name
                    )
                })

                catalogDao.upsertInsuranceTypes(insuranceTypes.map {
                    EnsInsuranceTypeEntity(
                        id = it.id,
                        name = it.name,
                        minPremium = it.minPremium
                    )
                })
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return getCompanies()
    }

    suspend fun getCompanies(): List<String> {
        return catalogDao.getCompanies().map { it.name }
    }

    suspend fun getInsuranceTypes(): List<String> {
        return catalogDao.getInsuranceTypes().map { it.name }
    }

    override suspend fun syncList() {

        try {

            val response = api.getAll()

            if (response.isSuccessful && response.body()?.data != null) {
                dao.upsertAll(response.body()!!.data!!)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(
        item: EnsEntity,
        isNew: Boolean
    ): Boolean {

        errorMessage = ""

        try {

            val body = mapOf(
                "id" to item.id,
                "name" to item.name,
                "firstName" to item.firstName,
                "lastName" to item.lastName,
                "phone" to item.phone.toString(),
                "email" to item.email,
                "address" to item.address,
                "policyNum" to item.policyNum,
                "company" to item.company,
                "insuranceType" to item.insuranceType,
                "premium" to item.premium,
                "startDate" to item.startDate,
                "expirationDate" to item.expirationDate,
                "createdBy" to item.createdBy
            )

            val res = if (isNew) {
                api.create(body)
            } else {
                api.update(item.recordId, body)
            }

            val updated = res.body()?.data

            if (res.isSuccessful && updated != null) {
                dao.upsert(updated)
                return true
            }

            val error = res.errorBody()?.string()

            if (!error.isNullOrBlank()) {

                val json = JsonParser.parseString(error).asJsonObject
                val responseCode = json.get("responseCode")?.asString
                val message = json.get("message")?.asString

                errorMessage = when (responseCode) {

                    "POLICY_NUMBER_DUPLICATE" ->
                        message ?: "Número de póliza duplicado."

                    else ->
                        message ?: "Error al guardar la póliza."
                }

            } else {
                errorMessage = "Error al guardar la póliza."
            }

            return false

        } catch (e: Exception) {

            e.printStackTrace()
            errorMessage = "No se pudo guardar la póliza."
            return false
        }
    }

    override suspend fun delete(id: String): Boolean {

        try {

            val response = api.delete(id)

            if (response.isSuccessful) {
                dao.deleteById(id)
                return true
            }

            return false

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}