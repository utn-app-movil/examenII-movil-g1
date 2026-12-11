package cr.ac.utn.examenI.data.remote.catalog

data class LicenseTypeDto(val code: String = "", val name: String = "")
data class ValidityYearDto(val licenseType: String = "", val years: Int = 0)

data class LicCatalogDto(
    val licenseTypes: List<LicenseTypeDto>? = null,
    val validityYears: List<ValidityYearDto>? = null
)
