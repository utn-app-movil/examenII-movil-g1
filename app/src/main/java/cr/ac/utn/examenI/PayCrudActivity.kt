package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.AdapterView
import android.view.View
import android.text.Editable
import android.text.TextWatcher
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.PayModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.PayViewModel
import kotlinx.coroutines.launch

class PayCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtSalary: EditText
    private lateinit var txtExtraHours: EditText
    private lateinit var spnPosition: Spinner
    private lateinit var txtDeductions: TextView
    private lateinit var txtNetSalary: TextView
    private var positions = emptyList<MasterCatalogEntity>()
    private var deductionRate = 0.0
    private var ready = false
    private var busy = false

    private val viewModel: PayViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pay_crud)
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
        txtSalary = findViewById(R.id.txtSalary)
        txtExtraHours = findViewById(R.id.pay_txtExtraHours)
        spnPosition = findViewById(R.id.pay_spnPosition)
        txtDeductions = findViewById(R.id.pay_txtDeductions)
        txtNetSalary = findViewById(R.id.pay_txtNetSalary)
        currentId = intent.getStringExtra(EXTRA_ID)

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { updatePreview() }
            override fun afterTextChanged(s: Editable?) {}
        }
        txtSalary.addTextChangedListener(watcher)
        txtExtraHours.addTextChangedListener(watcher)
        spnPosition.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { updatePreview() }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            positions = viewModel.positions()
            val deductions = viewModel.deductions()
            deductionRate = deductions.sumOf { it.numericValue ?: 0.0 }
            spnPosition.adapter = ArrayAdapter(this@PayCrudActivity, android.R.layout.simple_spinner_item,
                positions.map { it.description }).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            ready = positions.isNotEmpty() && deductions.isNotEmpty()
            if (!ready) Toast.makeText(this@PayCrudActivity, "No se pudo cargar el catálogo de nómina.", Toast.LENGTH_LONG).show()
            currentId?.let { loadExistingData(it) }
            updatePreview()
        }
    }

    private fun updatePreview() {
        val salary = txtSalary.text.toString().toDoubleOrNull() ?: 0.0
        val hours = txtExtraHours.text.toString().toDoubleOrNull() ?: 0.0
        val rate = positions.getOrNull(spnPosition.selectedItemPosition)?.numericValue ?: 0.0
        val deductions = salary * deductionRate / 100.0
        val net = salary + hours * rate - deductions
        txtDeductions.text = "₡ %.2f".format(deductions)
        txtNetSalary.text = "₡ %.2f".format(net)
    }

    private suspend fun loadExistingData(id: String) {
        val item = viewModel.getById(id)
        if (item == null) {
            ready = false
            Toast.makeText(this, viewModel.lastMessage.ifBlank { "No se encontró el registro." }, Toast.LENGTH_LONG).show()
            return
        }
        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(item.phone.toString())
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtSalary.setText(item.baseSalary.toString())
        txtExtraHours.setText(item.overtimeHours.toString())
        val index = positions.indexOfFirst { it.description == item.position }
        if (index >= 0) spnPosition.setSelection(index) else ready = false
        txtDeductions.text = "₡ %.2f".format(item.deductions)
        txtNetSalary.text = "₡ %.2f".format(item.netSalary)
    }

    private fun doSave() {
        if (busy) return
        if (!ready) {
            Toast.makeText(this, "Catálogo o registro no disponible.", Toast.LENGTH_LONG).show()
            return
        }
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val baseSalary = txtSalary.text.toString().toDoubleOrNull()
        val hours = txtExtraHours.text.toString().trim().ifEmpty { "0" }.toDoubleOrNull()
        val position = positions.getOrNull(spnPosition.selectedItemPosition)?.description.orEmpty()
        val error = when {
            !id.matches(Regex("[0-9]{9,12}")) -> "Cédula: ingrese de 9 a 12 dígitos."
            name.isBlank() || firstName.isBlank() || lastName.isBlank() -> "Complete el nombre y los apellidos."
            !phoneText.matches(Regex("[1-9][0-9]{7}")) -> "Teléfono: ingrese 8 dígitos."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Correo electrónico inválido."
            address.isBlank() -> "Complete la dirección."
            position.isBlank() -> "Seleccione un puesto."
            baseSalary == null || !baseSalary.isFinite() || baseSalary <= 0 -> "Salario bruto: debe ser mayor a cero."
            hours == null || !hours.isFinite() || hours < 0 -> "Horas extra: deben ser mayores o iguales a cero."
            else -> null
        }
        if (error != null) { Toast.makeText(this, error, Toast.LENGTH_LONG).show(); return }
        val model = PayModel(
            recordId = currentId.orEmpty(), id = id, name = name, firstName = firstName,
            lastName = lastName, phone = phoneText.toInt(), email = email, address = address,
            position = position, baseSalary = baseSalary!!, overtimeHours = hours!!
        )
        busy = true
        lifecycleScope.launch {
            try {
                val success = viewModel.save(model, currentId.isNullOrEmpty())
                if (success) {
                    Toast.makeText(this@PayCrudActivity, viewModel.lastMessage.ifBlank { getString(R.string.TextSaveSuccess) }, Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this@PayCrudActivity, viewModel.lastMessage.ifBlank { getString(R.string.TextSaveError) }, Toast.LENGTH_LONG).show()
                }
            } finally { busy = false }
        }
    }

    private fun doDelete() {
        if (busy) return
        val recordId = currentId ?: return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                busy = true
                try {
                    val success = viewModel.delete(recordId)
                    if (success) {
                        Toast.makeText(this@PayCrudActivity, viewModel.lastMessage.ifBlank { getString(R.string.TextDeleteSuccess) }, Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@PayCrudActivity, viewModel.lastMessage.ifBlank { getString(R.string.TextDeleteError) }, Toast.LENGTH_LONG).show()
                    }
                } finally { busy = false }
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
