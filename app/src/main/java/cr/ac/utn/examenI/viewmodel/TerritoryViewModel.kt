package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.TerritoryApiService
import cr.ac.utn.examenI.data.repository.TerritoryRepository

class TerritoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = TerritoryRepository(db.territoryDao(), ApiClient.createService(TerritoryApiService::class.java))

    fun getProvinces() = repository.getProvincesFlow()
    fun getCantons(provinceId: String) = repository.getCantonsFlow(provinceId)
    fun getDistricts(cantonId: String) = repository.getDistrictsFlow(cantonId)

    suspend fun syncTerritory() = repository.syncTerritory()
}
