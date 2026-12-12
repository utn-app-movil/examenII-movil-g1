package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_tipos_seguro")
data class EnsInsuranceTypeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val minPremium: Double
)