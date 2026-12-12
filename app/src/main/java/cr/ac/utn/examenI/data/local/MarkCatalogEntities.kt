package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_canales_difusion")
data class MarkChannelEntity(
    @PrimaryKey val id: String,
    val name: String
)

@Entity(tableName = "tbl_limites_presupuesto")
data class MarkBudgetLimitEntity(
    @PrimaryKey val channel: String,
    val maxBudget: Double
)