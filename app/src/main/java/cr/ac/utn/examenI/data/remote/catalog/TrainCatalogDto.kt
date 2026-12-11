package cr.ac.utn.examenI.data.remote.catalog

data class CourseDto(val id: String = "", val name: String = "", val hours: Int = 0)
data class MinimumGradeDto(val id: String = "", val minGrade: Double = 0.0)

data class TrainCatalogDto(
    val courses: List<CourseDto>? = null,
    val minimumGrade: List<MinimumGradeDto>? = null
)
