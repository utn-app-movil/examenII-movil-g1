package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_limites_sinpe")
data class SinpeLimitEntity(
    @PrimaryKey val code: String = "",
    val description: String = "",
    val amount: Double = 0.0
)
