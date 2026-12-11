package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.EveModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.EveViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class EveCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtInstitution: EditText
    private lateinit var txtVenue: EditText
    private lateinit var txtSeatNum: EditText
    private lateinit var spnEventType: Spinner
    private lateinit var txtDateTime: EditText

    private val viewModel: EveViewModel by viewModels()
    private var currentId: String? = null
    private var eventTypes = mutableListOf("Teatro", "Cine", "Concierto", "Conferencia")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eve_crud)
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
        txtInstitution = findViewById(R.id.txtInstitution)
        txtVenue = findViewById(R.id.txtVenue)
        txtSeatNum = findViewById(R.id.txtSeatNum)
        spnEventType = findViewById(R.id.spnEventType)
        txtDateTime = findViewById(R.id.txtDateTime)

        updateSpinner()

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()
            if (fetched.isNotEmpty()) {
                eventTypes.clear()
                eventTypes.addAll(fetched)
                updateSpinner()
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now().plusDays(1)))
        }


    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, eventTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnEventType.adapter = adapter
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
            txtInstitution.setText(item.institution)
            txtVenue.setText(item.venue)
            txtSeatNum.setText(item.seatNumber)
            val pos = eventTypes.indexOf(item.eventType)
            if (pos >= 0) spnEventType.setSelection(pos)
            txtDateTime.setText(item.eventDateTime)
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
        val institution = txtInstitution.text.toString().trim()
        val venue = txtVenue.text.toString().trim()
        val seat = txtSeatNum.text.toString().trim()
        val eventType = spnEventType.selectedItem?.toString() ?: ""
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || venue.isEmpty() || seat.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val dt = util.parseStringToDateTimeModern(dateTimeStr)
        if (dt == null) {
            Toast.makeText(this, "Formato de fecha y hora inválido (yyyy-MM-dd HH:mm)", Toast.LENGTH_SHORT).show()
            return
        }

        if (!dt.isAfter(LocalDateTime.now())) {
            Toast.makeText(this, "La fecha del evento debe ser posterior a la actual.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = EveModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            institution = institution,
            venue = venue,
            seatNumber = seat,
            eventType = eventType,
            eventDateTime = dateTimeStr
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@EveCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@EveCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun doDelete() {
        val id = txtId.text.toString().trim()
        if (id.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)
                if (success) {
                    Toast.makeText(this@EveCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EveCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
