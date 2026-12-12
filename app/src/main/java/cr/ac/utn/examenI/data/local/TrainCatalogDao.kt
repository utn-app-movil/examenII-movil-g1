package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface TrainCatalogDao {
    @Upsert
    suspend fun upsertCourses(courses: List<CourseEntity>)

    @Query("SELECT * FROM tbl_cursos ORDER BY name")
    suspend fun getCourses(): List<CourseEntity>

    @Upsert
    suspend fun upsertMinimumGrades(grades: List<MinimumGradeEntity>)

    @Query("SELECT * FROM tbl_nota_minima LIMIT 1")
    suspend fun getMinimumGrade(): MinimumGradeEntity?
}