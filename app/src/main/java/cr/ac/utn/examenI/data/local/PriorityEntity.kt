package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_prioridades")
data class PriorityEntity(
    @PrimaryKey val id: Int = 0,
    val name: String = ""
)
