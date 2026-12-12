package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_bancos")
data class BankEntity(
    @PrimaryKey val code: String = "",
    val name: String = ""
)
