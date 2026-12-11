package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*

class TerritoryRepository(
    private val dao: TerritoryDao,
    private val api: TerritoryApiService
) {
    fun getProvincesFlow() = dao.getAllProvincesFlow()
    fun getCantonsFlow(provinceId: String) = dao.getCantonsByProvinceFlow(provinceId)
    fun getDistrictsFlow(cantonId: String) = dao.getDistrictsByCantonFlow(cantonId)

    suspend fun syncTerritory() {
        try {
            val response = api.getTerritoryHierarchy()
            if (response.isSuccessful && response.body()?.data != null) {
                val provincesDto = response.body()!!.data!!
                val provinceEntities = provincesDto.map { ProvinceEntity(id = it.id, name = it.name) }
                val cantonEntities = mutableListOf<CantonEntity>()
                val districtEntities = mutableListOf<DistrictEntity>()

                provincesDto.forEach { prov ->
                    prov.cantons?.forEach { cant ->
                        cantonEntities.add(CantonEntity(id = cant.id, provinceId = prov.id, name = cant.name))
                        cant.districts?.forEach { dist ->
                            districtEntities.add(DistrictEntity(id = dist.id, cantonId = cant.id, name = dist.name))
                        }
                    }
                }

                dao.upsertProvinces(provinceEntities)
                dao.upsertCantons(cantonEntities)
                dao.upsertDistricts(districtEntities)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
