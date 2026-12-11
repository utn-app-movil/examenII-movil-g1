package cr.ac.utn.examenI.domain.model

data class TrainModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val courseName: String = "",
    val instructor: String = "",
    val hours: Int = 0,
    val grade: Double = 0.0,
    val status: String = "",
    val completionDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName - Curso: $courseName ($status)".trim()
}
