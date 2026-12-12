package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_tasas_cambio")
data class ExchRateEntity(
    @PrimaryKey val code: String,
    val name: String,
    val rate: Double
)
