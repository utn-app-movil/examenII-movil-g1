package cr.ac.utn.examenI

import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.AuthApiService
import cr.ac.utn.examenI.data.remote.LoginRequest
import cr.ac.utn.examenI.data.remote.DashApiService
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*

class ApiIntegrationTest {

    @Test
    fun testAzureApiLoginEndpoint() = runBlocking {
        val authService = ApiClient.createService(AuthApiService::class.java)
        val response = authService.login(LoginRequest("estudiante@utn.ac.cr", "Password123!"))
        
        assertNotNull("API response must not be null", response)
        println("Login API Response Code: ${response.code()}")
        assertTrue("API endpoint is reachable and returned a status code", response.code() > 0)
    }

    @Test
    fun testAzureApiDashboardCatalogEndpoint() = runBlocking {
        val dashService = ApiClient.createService(DashApiService::class.java)
        val response = dashService.getCatalog()
        
        assertNotNull("Dashboard Catalog response must not be null", response)
        println("Dashboard Catalog API Response Code: ${response.code()}")
        if (response.isSuccessful) {
            val catalog = response.body()?.data
            println("Contribution Types count: ${catalog?.contributionTypes?.size ?: 0}")
            println("Fiscal Years count: ${catalog?.fiscalYears?.size ?: 0}")
        }
        assertTrue("Dashboard catalog endpoint is reachable", response.code() > 0)
    }

    @Test
    fun testAzureApiDashboardListEndpoint() = runBlocking {
        val dashService = ApiClient.createService(DashApiService::class.java)
        val response = dashService.getAll()
        
        assertNotNull("Dashboard List response must not be null", response)
        println("Dashboard List API Response Code: ${response.code()}")
        if (response.isSuccessful) {
            val list = response.body()?.data
            println("Dashboard items count from server: ${list?.size ?: 0}")
        }
        assertTrue("Dashboard list endpoint is reachable", response.code() > 0)
    }
}
