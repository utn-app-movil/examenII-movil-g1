package cr.ac.utn.examenI

import androidx.test.ext.junit.runners.AndroidJUnit4
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.AuthApiService
import cr.ac.utn.examenI.data.remote.LoginRequest
import cr.ac.utn.examenI.data.remote.DashApiService
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun testApiConnectionAndLogin() = runBlocking {
        val authService = ApiClient.createService(AuthApiService::class.java)
        val response = authService.login(LoginRequest("estudiante@utn.ac.cr", "Password123!"))
        
        assertNotNull("Response should not be null", response)
        assertTrue("API should respond with HTTP code", response.code() > 0)
    }

    @Test
    fun testDashboardCatalogEndpoint() = runBlocking {
        val dashService = ApiClient.createService(DashApiService::class.java)
        val response = dashService.getCatalog()
        
        assertNotNull("Catalog response should not be null", response)
        assertTrue("Catalog endpoint should be reachable", response.code() > 0)
    }
}
