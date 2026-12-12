package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_puestos")
data class PayPositionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val overtimeRate: Double
)

@Entity(tableName = "tbl_porcentajes_ley")
data class PayDeductionEntity(
    @PrimaryKey val code: String,
    val name: String,
    val percentage: Double,
    val active: Boolean
)

@Entity(tableName = "tbl_tasas_cambio")
data class CurrencyRateEntity(
    @PrimaryKey val code: String,
    val name: String,
    val rate: Double
)
