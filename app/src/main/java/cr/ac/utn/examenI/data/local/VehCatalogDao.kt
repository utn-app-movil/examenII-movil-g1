package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface VehCatalogDao {
    @Upsert
    suspend fun upsertBrands(items: List<VehBrandEntity>)

    @Upsert
    suspend fun upsertTypes(items: List<VehTypeEntity>)

    @Query("SELECT * FROM tbl_marcas ORDER BY name")
    suspend fun getBrands(): List<VehBrandEntity>

    @Query("SELECT * FROM tbl_tipos_vehiculo ORDER BY name")
    suspend fun getTypes(): List<VehTypeEntity>
}
