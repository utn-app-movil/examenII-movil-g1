package cr.ac.utn.examenI.data.remote

data class ApiResponse<T>(
    val data: T? = null,
    val responseCode: String? = null,
    val message: String? = null
)
