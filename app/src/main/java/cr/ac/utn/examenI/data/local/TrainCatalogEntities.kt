package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_cursos")
data class CourseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val hours: Int
)

@Entity(tableName = "tbl_nota_minima")
data class MinimumGradeEntity(
    @PrimaryKey val id: String,
    val minGrade: Double
)