
package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.data.repository.VacRepository
import cr.ac.utn.examenI.domain.model.VacModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VacViewModel(
    application: Application
) : AndroidViewModel(application), IBaseViewModel<VacModel> {

    private val repository =
        RepositoryFactory.getVacRepository(application)

    private val database = AppDatabase.getInstance(application)
    private val sessionDao = database.userSessionDao()
    private val catalogDao = database.masterCatalogDao()

    override val itemsFlow: Flow<List<VacModel>> =
        repository.getAllFlow().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getById(id: String): VacModel? =
        repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> =
        repository.fetchCatalog()

    override suspend fun syncList() =
        repository.syncList()

    suspend fun getVaccineCatalog(): List<MasterCatalogEntity> =
        catalogDao.getByCategory(VacRepository.VACCINE_CATEGORY)

    suspend fun getBoosterCatalog(): List<MasterCatalogEntity> =
        catalogDao.getByCategory(VacRepository.BOOSTER_CATEGORY)

    override suspend fun save(
        item: VacModel,
        isNew: Boolean
    ): Boolean {
        val session = sessionDao.getSession() ?: return false

        if (session.userId.isBlank()) return false

        val entity = item.toEntity().copy(
            createdBy = session.userId
        )

        return repository.save(entity, isNew)
    }

    override suspend fun delete(id: String): Boolean =
        repository.delete(id)
}
