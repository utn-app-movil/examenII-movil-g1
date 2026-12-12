package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.domain.model.FliModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.FliViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class FliCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnOriginCountry: Spinner
    private lateinit var spnDestCountry: Spinner
    private lateinit var spnAirline: Spinner
    private lateinit var txtPassengers: EditText
    private lateinit var txtFlightNum: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: FliViewModel by viewModels()
    private var currentId: String? = null

    private var airportList = listOf(
        "San José (SJO)",
        "Liberia (LIR)",
        "Bogotá (BOG)",
        "Ciudad de Panamá (PTY)",
        "Miami (MIA)",
        "Ciudad de México (MEX)",
        "Madrid (MAD)"
    )

    private var airlineList = listOf(
        "Avianca",
        "Copa Airlines",
        "American Airlines",
        "Aeroméxico",
        "Iberia"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_fli_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        spnOriginCountry = findViewById(R.id.spnOriginCountry)
        spnDestCountry = findViewById(R.id.spnDestCountry)
        spnAirline = findViewById(R.id.spnAirline)
        txtPassengers = findViewById(R.id.txtPassengers)
        txtFlightNum = findViewById(R.id.txtFlightNum)
        txtDateTime = findViewById(R.id.txtDateTime)

        setupSpinners()

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtPassengers.setText("1")
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now().plusDays(2)))
        }

        lifecycleScope.launch {
            val airports = viewModel.fetchCatalog()
            val airlines = viewModel.fetchAirlinesCatalog()
            if (airports.isNotEmpty()) {
                airportList = airports
            }
            if (airlines.isNotEmpty()) {
                airlineList = airlines
            }
            setupSpinners()
            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            }
        }
    }

    private fun setupSpinners() {
        val airportAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, airportList)
        airportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnOriginCountry.adapter = airportAdapter
        spnDestCountry.adapter = airportAdapter

        val airlineAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, airlineList)
        airlineAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnAirline.adapter = airlineAdapter
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)

            val originPos = airportList.indexOfFirst { it.equals(item.originCountry, ignoreCase = true) }
            if (originPos >= 0) spnOriginCountry.setSelection(originPos)

            val destPos = airportList.indexOfFirst { it.equals(item.destCountry, ignoreCase = true) }
            if (destPos >= 0) spnDestCountry.setSelection(destPos)

            val airlinePos = airlineList.indexOfFirst { it.equals(item.airline, ignoreCase = true) }
            if (airlinePos >= 0) spnAirline.setSelection(airlinePos)

            txtPassengers.setText(item.passengers.toString())
            txtFlightNum.setText(item.flightNumber)
            txtDateTime.setText(item.flightDateTime)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().toIntOrNull() ?: 0
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val origin = spnOriginCountry.selectedItem?.toString() ?: ""
        val destination = spnDestCountry.selectedItem?.toString() ?: ""
        val airline = spnAirline.selectedItem?.toString() ?: ""
        val passengers = txtPassengers.text.toString().toIntOrNull() ?: 1
        val flightNum = txtFlightNum.text.toString().trim().uppercase()
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || flightNum.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val flightNumRegex = Regex("^[A-Za-z0-9]{2,4}-?[A-Za-z0-9]{1,5}$")
        if (!flightNum.matches(flightNumRegex)) {
            Toast.makeText(this, "Formato de número de vuelo inválido (ej. AB1234, CM-412).", Toast.LENGTH_SHORT).show()
            return
        }

        if (origin.equals(destination, ignoreCase = true)) {
            Toast.makeText(this, "El país de origen y destino seleccionado no pueden ser iguales.", Toast.LENGTH_SHORT).show()
            return
        }

        val dt = util.parseStringToDateTimeModern(dateTimeStr)
        if (dt == null) {
            Toast.makeText(this, "Formato de fecha y hora inválido (yyyy-MM-dd HH:mm)", Toast.LENGTH_SHORT).show()
            return
        }

        if (!dt.isAfter(LocalDateTime.now())) {
            Toast.makeText(this, "La fecha del vuelo debe ser posterior a la actual.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val session = AppDatabase.getInstance(applicationContext).userSessionDao().getSession()
            val userId = session?.userId ?: "USR-001"

            val model = FliModel(
                recordId = currentId ?: "",
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                email = email,
                address = address,
                originCountry = origin,
                destCountry = destination,
                airline = airline,
                passengers = passengers,
                flightNumber = flightNum,
                flightDateTime = dateTimeStr,
                createdBy = userId
            )

            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@FliCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val errorMsg = viewModel.lastError ?: "Error al guardar en el servidor"
                Toast.makeText(this@FliCrudActivity, errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun doDelete() {
        val recordIdToDelete = currentId.takeIf { !it.isNullOrEmpty() } ?: txtId.text.toString().trim()
        if (recordIdToDelete.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(recordIdToDelete)
                if (success) {
                    Toast.makeText(this@FliCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val errorMsg = viewModel.lastError ?: getString(R.string.TextDeleteError)
                    Toast.makeText(this@FliCrudActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.mnu_save -> { doSave(); true }
            R.id.mnu_delete -> { doDelete(); true }
            R.id.mnu_cancel -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
