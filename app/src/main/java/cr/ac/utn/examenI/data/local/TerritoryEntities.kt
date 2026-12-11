package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_provincias")
data class ProvinceEntity(
    @PrimaryKey val id: String,
    val name: String
)

@Entity(
    tableName = "tbl_cantones",
    foreignKeys = [
        ForeignKey(
            entity = ProvinceEntity::class,
            parentColumns = ["id"],
            childColumns = ["provinceId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CantonEntity(
    @PrimaryKey val id: String,
    val provinceId: String,
    val name: String
)

@Entity(
    tableName = "tbl_distritos",
    foreignKeys = [
        ForeignKey(
            entity = CantonEntity::class,
            parentColumns = ["id"],
            childColumns = ["cantonId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DistrictEntity(
    @PrimaryKey val id: String,
    val cantonId: String,
    val name: String
)
