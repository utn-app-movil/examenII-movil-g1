package cr.ac.utn.examenI

import com.google.gson.Gson
import cr.ac.utn.examenI.data.local.toEntity
import cr.ac.utn.examenI.data.remote.catalog.EveRegistrationDto
import cr.ac.utn.examenI.domain.model.EveModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Event Registration DTO mapping and domain model inheritance.
 */
class EveRegistrationTest {

    @Test
    fun dtoJsonDeserialization_mapsApiFieldsToEntityCorrectly() {
        val apiJson = """
            {
              "recordId": "EVE-0001",
              "id": "606660777",
              "name": "Andrea",
              "firstName": "Castro",
              "lastName": "Solís",
              "phone": "81112233",
              "email": "andrea@gmail.com",
              "address": "San José, Montes de Oca",
              "institution": "UTN",
              "venue": "Auditorio Principal",
              "seatNum": "A-12",
              "eventType": "Teatro",
              "dateTime": "2027-06-20 20:00",
              "createdBy": "USR-001"
            }
        """.trimIndent()

        val dto = Gson().fromJson(apiJson, EveRegistrationDto::class.java)
        val entity = dto.toEntity(
            province = "San José",
            canton = "San José Central",
            district = "Carmen"
        )

        assertEquals("EVE-0001", entity.recordId)
        assertEquals("606660777", entity.id)
        assertEquals(81112233, entity.phone)
        assertEquals("A-12", entity.seatNumber)
        assertEquals("2027-06-20 20:00", entity.eventDateTime)
        assertEquals("USR-001", entity.createdBy)
        assertEquals("San José", entity.province)
    }

    @Test
    fun eveModel_inheritsFromPersonAndConvertsRoundTrip() {
        val model = EveModel(
            recordId = "EVE-0002",
            id = "112230445",
            name = "Isaac",
            firstName = "Mora",
            lastName = "Rojas",
            phone = 88887777,
            email = "isaac@utn.ac.cr",
            address = "Puntarenas",
            institution = "UTN",
            venue = "Salón Marina Puntarenas",
            seatNumber = "B-05",
            eventType = "Concierto",
            eventDateTime = "2027-08-15 19:00",
            province = "Puntarenas",
            canton = "Puntarenas",
            district = "Puntarenas",
            createdBy = "USR-001"
        )

        val roundTrip = model.toEntity().toDomain()
        assertEquals(model.recordId, roundTrip.recordId)
        assertEquals(model.seatNumber, roundTrip.seatNumber)
        assertTrue(roundTrip.fullName.contains("Salón Marina Puntarenas"))
        assertTrue(roundTrip.fullName.contains("B-05"))
    }
}
