package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_sedes_biblioteca")
data class LibBranchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val maxLoanDays: Int
)