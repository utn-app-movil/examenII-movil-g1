package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface EnsCatalogDao {

    @Query("SELECT * FROM tbl_empresas_aseguradoras")
    suspend fun getCompanies(): List<EnsCompanyEntity>

    @Query("SELECT * FROM tbl_tipos_seguro")
    suspend fun getInsuranceTypes(): List<EnsInsuranceTypeEntity>

    @Upsert
    suspend fun upsertCompanies(items: List<EnsCompanyEntity>)

    @Upsert
    suspend fun upsertInsuranceTypes(
        items: List<EnsInsuranceTypeEntity>
    )
}