package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_marcas")
data class VehBrandEntity(
    @PrimaryKey val id: String,
    val name: String
)

@Entity(tableName = "tbl_tipos_vehiculo")
data class VehTypeEntity(
    @PrimaryKey val id: String,
    val name: String
)
