package cr.ac.utn.examenI

import android.app.AlertDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.remote.MedRecordRequest
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.MedViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MedCrudActivity : AppCompatActivity() {
    private lateinit var patientId: EditText
    private lateinit var name: EditText
    private lateinit var firstName: EditText
    private lateinit var lastName: EditText
    private lateinit var phone: EditText
    private lateinit var email: EditText
    private lateinit var address: EditText
    private lateinit var bloodPressure: EditText
    private lateinit var weight: EditText
    private lateinit var height: EditText
    private lateinit var oxygen: EditText
    private lateinit var dateTime: EditText
    private lateinit var selectedLabel: TextView
    private val viewModel: MedViewModel by viewModels()
    private var recordId: String? = null
    private var catalog = emptyList<String>()
    private val selected = linkedSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_med_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        patientId = findViewById(R.id.txtId)
        name = findViewById(R.id.txtName)
        firstName = findViewById(R.id.txtFirstName)
        lastName = findViewById(R.id.txtLastName)
        phone = findViewById(R.id.txtPhone)
        email = findViewById(R.id.txtEmail)
        address = findViewById(R.id.txtAddress)
        bloodPressure = findViewById(R.id.txtBP)
        weight = findViewById(R.id.txtWeight)
        height = findViewById(R.id.txtHeight)
        oxygen = findViewById(R.id.txtOxygen)
        dateTime = findViewById(R.id.txtDateTime)
        selectedLabel = findViewById(R.id.med_txtMedications)
        findViewById<Button>(R.id.med_btnMedications).setOnClickListener { chooseMedications() }
        recordId = intent.getStringExtra(EXTRA_ID)
        if (recordId.isNullOrBlank()) dateTime.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
        lifecycleScope.launch {
            try {
                viewModel.fetchCatalog()
                catalog = viewModel.savedMedications()
                recordId?.let { loadRecord(it) }
            } catch (error: Exception) { showError(error) }
        }
    }

    private suspend fun loadRecord(id: String) {
        val item = viewModel.fetchRecord(id)
        patientId.setText(item.id)
        name.setText(item.name)
        firstName.setText(item.firstName)
        lastName.setText(item.lastName)
        phone.setText(item.phone)
        email.setText(item.email)
        address.setText(item.address)
        bloodPressure.setText(item.bloodPressure)
        weight.setText(item.weight.toString())
        height.setText(item.height.toString())
        oxygen.setText(item.oxygen.toString())
        dateTime.setText(item.dateTime)
        selected.clear()
        selected.addAll(item.medications)
        updateSelectedLabel()
    }

    private fun chooseMedications() {
        if (catalog.isEmpty()) {
            Toast.makeText(this, "No hay medicamentos disponibles", Toast.LENGTH_SHORT).show()
            return
        }
        val choices = catalog.toTypedArray()
        val checked = BooleanArray(choices.size) { selected.contains(choices[it]) }
        AlertDialog.Builder(this)
            .setTitle("Medicamentos")
            .setMultiChoiceItems(choices, checked) { _, index, isChecked -> checked[index] = isChecked }
            .setPositiveButton("Aceptar") { _, _ ->
                selected.clear()
                choices.forEachIndexed { index, medicine -> if (checked[index]) selected.add(medicine) }
                updateSelectedLabel()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun updateSelectedLabel() {
        selectedLabel.text = if (selected.isEmpty()) "Ningún medicamento seleccionado" else selected.joinToString(", ")
    }

    private fun doSave() {
        val idValue = patientId.text.toString().trim()
        val nameValue = name.text.toString().trim()
        val firstValue = firstName.text.toString().trim()
        val lastValue = lastName.text.toString().trim()
        val phoneValue = phone.text.toString().trim()
        val emailValue = email.text.toString().trim()
        val addressValue = address.text.toString().trim()
        val pressureValue = bloodPressure.text.toString().trim()
        val weightValue = weight.text.toString().toDoubleOrNull()
        val heightValue = height.text.toString().toDoubleOrNull()
        val oxygenValue = oxygen.text.toString().toDoubleOrNull()
        val dateValue = dateTime.text.toString().trim()
        if (listOf(idValue, nameValue, firstValue, lastValue, phoneValue, emailValue, addressValue, dateValue).any { it.isBlank() }) {
            Toast.makeText(this, "Complete los campos requeridos", Toast.LENGTH_SHORT).show()
            return
        }
        if (!pressureValue.matches(Regex("\\d{2,3}/\\d{2,3}"))) {
            bloodPressure.error = "Use el formato 120/80"
            return
        }
        if (selected.isEmpty()) {
            Toast.makeText(this, "Seleccione un medicamento", Toast.LENGTH_SHORT).show()
            return
        }
        if (weightValue == null || weightValue <= 0 || heightValue == null || heightValue <= 0 || oxygenValue == null || oxygenValue !in 0.0..100.0) {
            Toast.makeText(this, "Revise peso, altura y oxigenación", Toast.LENGTH_SHORT).show()
            return
        }
        try { LocalDateTime.parse(dateValue, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) }
        catch (_: Exception) { dateTime.error = "Use yyyy-MM-dd HH:mm"; return }
        lifecycleScope.launch {
            try {
                val request = MedRecordRequest(idValue, nameValue, firstValue, lastValue, phoneValue, emailValue,
                    addressValue, selected.toList(), pressureValue, weightValue, heightValue, oxygenValue,
                    dateValue, viewModel.currentUserId())
                viewModel.saveRecord(request, recordId)
                Toast.makeText(this@MedCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } catch (error: Exception) { showError(error) }
        }
    }

    private fun showError(error: Exception) {
        Toast.makeText(this, error.message ?: "Error de conexión", Toast.LENGTH_LONG).show()
    }

    private fun doDelete() {
        val id = recordId ?: return
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.TextDeleteQuestion))
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    try {
                        viewModel.deleteRecord(id)
                        Toast.makeText(this@MedCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                        finish()
                    } catch (error: Exception) { showError(error) }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        menu?.findItem(R.id.mnu_delete)?.isVisible = !recordId.isNullOrBlank()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.mnu_save -> { doSave(); true }
        R.id.mnu_delete -> { doDelete(); true }
        R.id.mnu_cancel -> { finish(); true }
        else -> super.onOptionsItemSelected(item)
    }
}
