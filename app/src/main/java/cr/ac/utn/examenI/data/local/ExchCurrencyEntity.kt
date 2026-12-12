package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_monedas")
data class ExchCurrencyEntity(
    @PrimaryKey val code: String,
    val name: String,
    val symbol: String = "",
    val dailyLimit: Double = 0.0
)
