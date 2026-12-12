package cr.ac.utn.examenI

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.PhaModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.PhaViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Calendar

class PhaCrudActivity : AppCompatActivity() {
    private lateinit var phaTxtId: EditText
    private lateinit var phaTxtName: EditText
    private lateinit var phaTxtFirstName: EditText
    private lateinit var phaTxtLastName: EditText
    private lateinit var phaTxtPhone: EditText
    private lateinit var phaTxtEmail: EditText
    private lateinit var phaTxtAddress: EditText
    private lateinit var phaLlMedications: LinearLayout
    private lateinit var phaTxtTotalAmount: EditText
    private lateinit var phaTxtDateTime: EditText

    private val viewModel: PhaViewModel by viewModels()
    private var currentRecordId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pha_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        phaTxtId = findViewById(R.id.pha_txtId)
        phaTxtName = findViewById(R.id.pha_txtName)
        phaTxtFirstName = findViewById(R.id.pha_txtFirstName)
        phaTxtLastName = findViewById(R.id.pha_txtLastName)
        phaTxtPhone = findViewById(R.id.pha_txtPhone)
        phaTxtEmail = findViewById(R.id.pha_txtEmail)
        phaTxtAddress = findViewById(R.id.pha_txtAddress)
        phaLlMedications = findViewById(R.id.pha_llMedications)
        phaTxtTotalAmount = findViewById(R.id.pha_txtTotalAmount)
        phaTxtDateTime = findViewById(R.id.pha_txtDateTime)

        phaTxtDateTime.setOnClickListener { showDateTimePicker() }

        currentRecordId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            val userId = viewModel.getCurrentUserId()
            if (userId == null) {
                Toast.makeText(this@PhaCrudActivity, getString(R.string.pha_no_session), Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            viewModel.fetchCatalog()
            val catalog = viewModel.getCatalogFromRoom()
            var selected = emptyList<String>()
            if (!currentRecordId.isNullOrEmpty()) {
                viewModel.syncList()
                val item = viewModel.getById(currentRecordId!!)
                if (item != null) {
                    fillForm(item)
                    selected = item.medicationTypes
                }
            }
            if (phaTxtDateTime.text.toString().isEmpty()) {
                phaTxtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
            }
            buildCheckBoxes(catalog, selected)
        }
    }

    private fun buildCheckBoxes(options: List<String>, selected: List<String>) {
        phaLlMedications.removeAllViews()
        for (option in options) {
            val checkBox = CheckBox(this)
            checkBox.text = option
            checkBox.isChecked = selected.contains(option)
            phaLlMedications.addView(checkBox)
        }
    }

    private fun fillForm(item: PhaModel) {
        phaTxtId.setText(item.id)
        phaTxtName.setText(item.name)
        phaTxtFirstName.setText(item.firstName)
        phaTxtLastName.setText(item.lastName)
        phaTxtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        phaTxtEmail.setText(item.email)
        phaTxtAddress.setText(item.address)
        phaTxtTotalAmount.setText(item.totalAmount.toString())
        phaTxtDateTime.setText(item.dateTime)
    }

    private fun getSelectedMedications(): List<String> {
        val selected = mutableListOf<String>()
        for (i in 0 until phaLlMedications.childCount) {
            val checkBox = phaLlMedications.getChildAt(i) as CheckBox
            if (checkBox.isChecked) selected.add(checkBox.text.toString())
        }
        return selected
    }

    private fun showDateTimePicker() {
        val now = LocalDateTime.now()
        val dateDialog = DatePickerDialog(this, { _, year, month, day ->
            TimePickerDialog(this, { _, hour, minute ->
                val value = LocalDateTime.of(year, month + 1, day, hour, minute)
                phaTxtDateTime.setText(util.formatDateTime(value))
            }, now.hour, now.minute, true).show()
        }, now.year, now.monthValue - 1, now.dayOfMonth)

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        dateDialog.datePicker.maxDate = calendar.timeInMillis
        dateDialog.show()
    }

    private fun validate(): String? {
        val id = phaTxtId.text.toString().trim()
        val name = phaTxtName.text.toString().trim()
        val firstName = phaTxtFirstName.text.toString().trim()
        val lastName = phaTxtLastName.text.toString().trim()
        val phone = phaTxtPhone.text.toString().trim()
        val email = phaTxtEmail.text.toString().trim()
        val address = phaTxtAddress.text.toString().trim()
        val amount = phaTxtTotalAmount.text.toString().trim().toDoubleOrNull()
        val dateTime = util.parseStringToDateTimeModern(phaTxtDateTime.text.toString())

        if (id.length < 9 || id.length > 12 || !id.all { it.isDigit() }) {
            return getString(R.string.pha_error_id)
        }
        if (name.isEmpty()) return getString(R.string.pha_error_name)
        if (firstName.isEmpty()) return getString(R.string.pha_error_first_name)
        if (lastName.isEmpty()) return getString(R.string.pha_error_last_name)
        if (phone.length != 8 || !phone.all { it.isDigit() }) {
            return getString(R.string.pha_error_phone)
        }
        if (!email.contains("@") || !email.substringAfter("@").contains(".")) {
            return getString(R.string.pha_error_email)
        }
        if (address.isEmpty()) return getString(R.string.pha_error_address)
        if (getSelectedMedications().isEmpty()) return getString(R.string.pha_error_medications)
        if (amount == null || amount <= 0) return getString(R.string.pha_error_total_amount)
        if (dateTime == null || dateTime.isAfter(LocalDateTime.now())) {
            return getString(R.string.pha_error_date_time)
        }
        return null
    }

    private fun doSave() {
        val error = validate()
        if (error != null) {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            return
        }

        val model = PhaModel(
            recordId = currentRecordId ?: "",
            id = phaTxtId.text.toString().trim(),
            name = phaTxtName.text.toString().trim(),
            firstName = phaTxtFirstName.text.toString().trim(),
            lastName = phaTxtLastName.text.toString().trim(),
            phone = phaTxtPhone.text.toString().trim().toIntOrNull() ?: 0,
            email = phaTxtEmail.text.toString().trim(),
            address = phaTxtAddress.text.toString().trim(),
            medicationTypes = getSelectedMedications(),
            totalAmount = phaTxtTotalAmount.text.toString().trim().toDoubleOrNull() ?: 0.0,
            dateTime = phaTxtDateTime.text.toString().trim()
        )

        lifecycleScope.launch {
            if (viewModel.getCurrentUserId() == null) {
                Toast.makeText(this@PhaCrudActivity, getString(R.string.pha_no_session), Toast.LENGTH_SHORT).show()
                return@launch
            }
            val success = viewModel.save(model, currentRecordId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@PhaCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val message = viewModel.getLastError() ?: getString(R.string.TextSaveError)
                Toast.makeText(this@PhaCrudActivity, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun doDelete() {
        if (currentRecordId.isNullOrEmpty()) {
            Toast.makeText(this, getString(R.string.pha_error_no_record), Toast.LENGTH_SHORT).show()
            return
        }
        val recordId = currentRecordId!!
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                if (viewModel.getCurrentUserId() == null) {
                    Toast.makeText(this@PhaCrudActivity, getString(R.string.pha_no_session), Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val success = viewModel.delete(recordId)
                if (success) {
                    Toast.makeText(this@PhaCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val message = viewModel.getLastError() ?: getString(R.string.TextDeleteError)
                    Toast.makeText(this@PhaCrudActivity, message, Toast.LENGTH_LONG).show()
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
