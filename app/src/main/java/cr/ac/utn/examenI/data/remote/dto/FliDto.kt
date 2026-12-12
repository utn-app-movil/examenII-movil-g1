package cr.ac.utn.examenI.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FliDto(
    @SerializedName("recordId")
    val recordId: String? = null,
    @SerializedName("id")
    val id: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("firstName")
    val firstName: String = "",
    @SerializedName("lastName")
    val lastName: String = "",
    @SerializedName("phone")
    val phone: String = "",
    @SerializedName("email")
    val email: String = "",
    @SerializedName("address")
    val address: String = "",
    @SerializedName("flightNumber")
    val flightNumber: String = "",
    @SerializedName("origin")
    val origin: String = "",
    @SerializedName("destination")
    val destination: String = "",
    @SerializedName("airline")
    val airline: String = "",
    @SerializedName("passengers")
    val passengers: Int = 1,
    @SerializedName("dateTime")
    val dateTime: String = "",
    @SerializedName("createdBy")
    val createdBy: String = "",
    @SerializedName("createdAt")
    val createdAt: String? = null,
    @SerializedName("updatedBy")
    val updatedBy: String? = null,
    @SerializedName("updatedAt")
    val updatedAt: String? = null
)
