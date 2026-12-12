package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.data.repository.TrainRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import cr.ac.utn.examenI.domain.model.TrainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrainViewModel(application: Application, private val repository: TrainRepository)
    : AndroidViewModel(application), IBaseViewModel<TrainModel> {

    override val itemsFlow: Flow<List<TrainModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): TrainModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: TrainModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    val lastMessage: String
        get() = repository.lastMessage

    suspend fun getCourses(): List<CourseEntity> = repository.getCourses()

    suspend fun getMinGrade(): Double = repository.getMinGrade()

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TrainViewModel(application, RepositoryFactory.getTrainRepository(application)) as T
        }
    }
}