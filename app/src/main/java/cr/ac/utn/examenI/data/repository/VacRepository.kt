
package cr.ac.utn.examenI.data.repository

import android.util.Log
import com.google.gson.JsonParser
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.ApiResponse
import cr.ac.utn.examenI.data.remote.VacApiService
import cr.ac.utn.examenI.data.remote.VacRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Response

class VacApiException(message: String) : Exception(message)

class VacRepository(
    dao: VacDao,
    private val catalogDao: MasterCatalogDao,
    private val api: VacApiService
) : IBaseRepository<VacEntity> {

    private val items =
        MutableStateFlow<List<VacEntity>>(emptyList())

    companion object {
        const val VACCINE_CATEGORY = "VAC_CATALOG"
        const val BOOSTER_CATEGORY = "VAC_BOOSTER_INTERVAL"
        private const val TAG = "VacRepository"
    }

    override fun getAllFlow(): Flow<List<VacEntity>> = items

    override suspend fun getById(id: String): VacEntity? {
        return requireData(
            api.getById(id),
            "RECORD_FOUND"
        )
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val catalog = requireData(
                api.getCatalog(),
                "CATALOG_FOUND"
            )

            val vaccines = checkNotNull(catalog.vaccines).map {
                MasterCatalogEntity(
                    code = "$VACCINE_CATEGORY:${it.id}",
                    category = VACCINE_CATEGORY,
                    description = it.name,
                    numericValue = it.totalDoses.toDouble()
                )
            }

            val boosters = checkNotNull(catalog.boosterIntervals).map {
                MasterCatalogEntity(
                    code = "$BOOSTER_CATEGORY:${it.vaccine}",
                    category = BOOSTER_CATEGORY,
                    description = it.vaccine,
                    numericValue = it.months.toDouble()
                )
            }

            catalogDao.upsertAll(vaccines + boosters)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Catalog synchronization failed")

            if (catalogDao.getByCategory(VACCINE_CATEGORY).isEmpty()) {
                throw e
            }
        }

        return catalogDao.getByCategory(VACCINE_CATEGORY)
            .map { it.description }
            .distinct()
            .sorted()
    }

    override suspend fun syncList() {
        items.value = requireData(
            api.getAll(),
            "RECORDS_FOUND"
        )
    }

    override suspend fun save(
        item: VacEntity,
        isNew: Boolean
    ): Boolean {

        val request = VacRequest(
            id = item.id,
            patientName = item.name,
            firstName = item.firstName,
            lastName = item.lastName,
            phone = item.phone.toString(),
            email = item.email,
            address = item.address,
            vaccineName = item.vaccineName,
            appliedDoses = item.doseNumber,
            nextDoseDate = item.nextDoseDate.ifBlank { null },
            createdBy = item.createdBy
        )

        if (isNew) {
            requireData(
                api.create(request),
                "RECORD_CREATED"
            )
        } else {
            check(item.recordId.isNotBlank())

            requireData(
                api.update(item.recordId, request),
                "RECORD_UPDATED"
            )
        }

        return true
    }

    override suspend fun delete(id: String): Boolean {
        requireData(
            api.delete(id),
            "RECORD_DELETED"
        )

        return true
    }

    private fun <T> requireData(
        response: Response<ApiResponse<T>>,
        expectedCode: String
    ): T {
        val body = response.body()

        if (
            response.isSuccessful &&
            body?.responseCode == expectedCode
        ) {
            body.data?.let { return it }
        }

        val error = runCatching {
            response.errorBody()?.string()?.let {
                JsonParser.parseString(it).asJsonObject
            }
        }.getOrNull()

        val code = error?.get("responseCode")?.asString
            ?: body?.responseCode

        val message = error?.get("message")?.asString
            ?: body?.message
            ?: "HTTP ${response.code()}"

        Log.w(TAG, "Request failed: ${response.code()} $code")

        throw VacApiException(message)
    }
}
