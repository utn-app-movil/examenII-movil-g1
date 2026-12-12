package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.MedRepository
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.MedApiService
import cr.ac.utn.examenI.data.remote.MedRecordDto
import cr.ac.utn.examenI.data.remote.MedRecordRequest

import cr.ac.utn.examenI.domain.model.MedModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MedViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<MedModel> {
    private val repository: MedRepository = AppDatabase.getInstance(application).let { db ->
        MedRepository(db.medDao(), db.masterCatalogDao(), ApiClient.createService(MedApiService::class.java))
    }

    suspend fun fetchRecords(): List<MedRecordDto> = repository.fetchRecords()
    suspend fun fetchRecord(recordId: String): MedRecordDto = repository.fetchRecord(recordId)
    suspend fun savedMedications(): List<String> = repository.savedMedications()
    suspend fun currentUserId(): String = AppDatabase.getInstance(getApplication()).userSessionDao().getSession()?.userId
        ?: throw IllegalStateException("No active session")
    suspend fun saveRecord(request: MedRecordRequest, recordId: String?) = repository.saveRecord(request, recordId)
    suspend fun deleteRecord(recordId: String) = repository.deleteRecord(recordId)

    override val itemsFlow: Flow<List<MedModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): MedModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: MedModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
