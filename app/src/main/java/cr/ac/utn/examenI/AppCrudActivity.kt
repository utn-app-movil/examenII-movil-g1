package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.AppModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class AppCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnDoctor: Spinner
    private lateinit var spnSpecialty: Spinner
    private lateinit var txtDateTime: EditText

    private val viewModel: AppViewModel by viewModels()
    private var currentId: String? = null
    private var doctorsBySpecialty = emptyMap<String, List<String>>()
    private var ready = false
    private var submitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_app_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.app_crud_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.app_txt_id)
        txtName = findViewById(R.id.app_txt_name)
        txtFirstName = findViewById(R.id.app_txt_first_name)
        txtLastName = findViewById(R.id.app_txt_last_name)
        txtPhone = findViewById(R.id.app_txt_phone)
        txtEmail = findViewById(R.id.app_txt_email)
        txtAddress = findViewById(R.id.app_txt_address)
        spnDoctor = findViewById(R.id.app_spn_doctor)
        spnSpecialty = findViewById(R.id.app_spn_specialty)
        txtDateTime = findViewById(R.id.app_txt_date_time)

        currentId = intent.getStringExtra(EXTRA_ID)
        lifecycleScope.launch {
            appRequest(R.string.app_load_error) {
                val specialties = viewModel.fetchCatalog()
                doctorsBySpecialty = specialties.associateWith { viewModel.getDoctors(it) }
                setOptions(spnSpecialty, specialties)
                val recordId = currentId
                val item = if (recordId == null) null else viewModel.getById(recordId)
                if (recordId != null && item == null) {
                    Toast.makeText(this@AppCrudActivity, R.string.TextDataNoFound, Toast.LENGTH_SHORT).show()
                    finish()
                    return@appRequest
                }
                if (item == null) {
                    txtDateTime.setText(util.formatDateTime(LocalDateTime.now().plusDays(1)))
                } else {
                    loadExistingData(item)
                    spnSpecialty.setSelection(specialties.indexOf(item.specialty))
                }
                var selectedSpecialty = spnSpecialty.selectedItem?.toString()
                updateDoctors(selectedSpecialty, item?.doctorName)
                spnSpecialty.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                        val specialty = specialties[position]
                        if (specialty != selectedSpecialty) {
                            selectedSpecialty = specialty
                            updateDoctors(specialty, null)
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>) {
                        selectedSpecialty = null
                        updateDoctors(null, null)
                    }
                }
                ready = true
                invalidateOptionsMenu()
            }
        }
    }

    private fun setOptions(spinner: Spinner, values: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, values)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun updateDoctors(specialty: String?, doctor: String?) {
        val doctors = doctorsBySpecialty[specialty].orEmpty()
        setOptions(spnDoctor, doctors)
        if (doctor != null) spnDoctor.setSelection(doctors.indexOf(doctor))
    }

    private fun loadExistingData(item: AppModel) {
        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(item.contactPhone)
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtDateTime.setText(item.appointmentDateTime)
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val doctor = spnDoctor.selectedItem?.toString().orEmpty()
        val specialty = spnSpecialty.selectedItem?.toString() ?: ""
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (listOf(id, name, firstName, lastName, phone, email, address, doctor, specialty).any { it.isBlank() }) {
            Toast.makeText(this, R.string.app_required_fields, Toast.LENGTH_SHORT).show()
            return
        }

        val dt = util.parseStringToDateTimeModern(dateTimeStr)
        if (dt == null || util.formatDateTime(dt) != dateTimeStr) {
            Toast.makeText(this, R.string.app_date_format, Toast.LENGTH_SHORT).show()
            return
        }

        if (!dt.isAfter(LocalDateTime.now())) {
            Toast.makeText(this, R.string.app_future_date, Toast.LENGTH_SHORT).show()
            return
        }

        val model = AppModel(
            recordId = currentId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            contactPhone = phone,
            email = email,
            address = address,
            doctorName = doctor,
            specialty = specialty,
            appointmentDateTime = dateTimeStr
        )

        submit(R.string.TextSaveSuccess, R.string.TextSaveError) {
            viewModel.save(model, currentId == null)
        }
    }

    private fun doDelete() {
        val id = currentId ?: return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            submit(R.string.TextDeleteSuccess, R.string.TextDeleteError) { viewModel.delete(id) }
        }
    }

    private fun submit(success: Int, error: Int, action: suspend () -> Boolean) {
        if (!ready || submitting) return
        submitting = true
        invalidateOptionsMenu()
        lifecycleScope.launch {
            try {
                appRequest(error) {
                    if (action()) {
                        Toast.makeText(this@AppCrudActivity, success, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@AppCrudActivity, error, Toast.LENGTH_SHORT).show()
                    }
                }
            } finally {
                submitting = false
                invalidateOptionsMenu()
            }
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.mnu_save).isEnabled = ready && !submitting
        menu.findItem(R.id.mnu_delete).apply {
            isVisible = currentId != null
            isEnabled = ready && !submitting
        }
        return super.onPrepareOptionsMenu(menu)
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
