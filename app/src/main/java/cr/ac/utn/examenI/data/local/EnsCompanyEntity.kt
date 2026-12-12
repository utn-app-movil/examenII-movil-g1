package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_empresas_aseguradoras")
data class EnsCompanyEntity(
    @PrimaryKey val code: String,
    val name: String
)