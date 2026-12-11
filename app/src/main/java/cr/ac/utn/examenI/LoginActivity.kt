package cr.ac.utn.examenI

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.UserSessionEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.AuthApiService
import cr.ac.utn.examenI.data.remote.LoginRequest
import cr.ac.utn.examenI.data.repository.TerritoryRepository
import cr.ac.utn.examenI.util.util
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var txtUsername: EditText
    private lateinit var txtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var pbLoading: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtUsername = findViewById(R.id.txtUsername)
        txtPassword = findViewById(R.id.txtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        pbLoading = findViewById(R.id.pbLoading)

        btnLogin.setOnClickListener { doLogin() }
    }

    private fun doLogin() {
        val username = txtUsername.text.toString().trim()
        val password = txtPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese usuario y contraseña.", Toast.LENGTH_SHORT).show()
            return
        }

        pbLoading.visibility = View.VISIBLE
        btnLogin.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val authService = ApiClient.createService(AuthApiService::class.java)
                val response = authService.login(LoginRequest(username, password))

                if (response.isSuccessful && response.body()?.data != null) {
                    val loginRes = response.body()!!.data!!
                    val db = AppDatabase.getInstance(applicationContext)

                    val session = UserSessionEntity(
                        token = loginRes.token,
                        userId = loginRes.user.id,
                        name = loginRes.user.name,
                        email = loginRes.user.email,
                        role = loginRes.user.role
                    )
                    db.userSessionDao().saveSession(session)
                    ApiClient.authToken = session.token

                    try {
                        val territoryRepo = TerritoryRepository(db.territoryDao(), ApiClient.createService(cr.ac.utn.examenI.data.remote.TerritoryApiService::class.java))
                        territoryRepo.syncTerritory()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    withContext(Dispatchers.Main) {
                        pbLoading.visibility = View.GONE
                        btnLogin.isEnabled = true
                        Toast.makeText(this@LoginActivity, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                        util.openActivity(this@LoginActivity, MainActivity::class.java)
                        finish()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        pbLoading.visibility = View.GONE
                        btnLogin.isEnabled = true
                        Toast.makeText(this@LoginActivity, "Credenciales incorrectas o error de conexión.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    pbLoading.visibility = View.GONE
                    btnLogin.isEnabled = true
                    Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
