package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TerritoryDao {
    @Query("SELECT * FROM tbl_provincias ORDER BY name ASC")
    fun getAllProvincesFlow(): Flow<List<ProvinceEntity>>

    @Query("SELECT * FROM tbl_provincias ORDER BY name ASC")
    suspend fun getAllProvinces(): List<ProvinceEntity>

    @Query("SELECT * FROM tbl_cantones WHERE provinceId = :provinceId ORDER BY name ASC")
    fun getCantonsByProvinceFlow(provinceId: String): Flow<List<CantonEntity>>

    @Query("SELECT * FROM tbl_cantones WHERE provinceId = :provinceId ORDER BY name ASC")
    suspend fun getCantonsByProvince(provinceId: String): List<CantonEntity>

    @Query("SELECT * FROM tbl_distritos WHERE cantonId = :cantonId ORDER BY name ASC")
    fun getDistrictsByCantonFlow(cantonId: String): Flow<List<DistrictEntity>>

    @Query("SELECT * FROM tbl_distritos WHERE cantonId = :cantonId ORDER BY name ASC")
    suspend fun getDistrictsByCanton(cantonId: String): List<DistrictEntity>

    @Upsert
    suspend fun upsertProvinces(items: List<ProvinceEntity>)

    @Upsert
    suspend fun upsertCantons(items: List<CantonEntity>)

    @Upsert
    suspend fun upsertDistricts(items: List<DistrictEntity>)
}
