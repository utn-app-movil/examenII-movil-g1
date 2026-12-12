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
import cr.ac.utn.examenI.domain.model.DashModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.DashViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DashCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnContributionType: Spinner
    private var activeYear = 0
    private lateinit var txtContributionsTotal: EditText
    private lateinit var txtMonth: EditText
    private lateinit var txtYear: EditText

    private val viewModel: DashViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dash_crud)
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
        spnContributionType = findViewById(R.id.spnContributionType)
        txtContributionsTotal = findViewById(R.id.txtContributionsTotal)
        txtMonth = findViewById(R.id.txtMonth)
        txtYear = findViewById(R.id.txtYear)

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            val types = viewModel.fetchCatalog()
            spnContributionType.adapter = ArrayAdapter(
                this@DashCrudActivity,
                android.R.layout.simple_spinner_dropdown_item,
                types
            )
            loadActiveYear()

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            }
        }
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
            txtContributionsTotal.setText(item.contributionsTotal.toString())
            txtMonth.setText(item.month.toString())
            txtYear.setText(item.year.toString())
        }
    }

    private suspend fun loadActiveYear() {
        val years = AppDatabase.getInstance(applicationContext)
            .masterCatalogDao()
            .getByCategory("DASH_FISCAL_YEAR")
        val active = years.firstOrNull { it.numericValue == 1.0 }
        activeYear = active?.description?.toIntOrNull() ?: 0
        if (activeYear > 0) {
            txtYear.hint = activeYear.toString()
            if (currentId.isNullOrEmpty() && txtYear.text.isEmpty()) {
                txtYear.setText(activeYear.toString())
            }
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

        val totalStr = txtContributionsTotal.text.toString().trim().replace(",", ".")
        val total = totalStr.toDoubleOrNull() ?: 0.0

        val monthStr = txtMonth.text.toString().trim()
        val monthVal = monthStr.toIntOrNull() ?: 1

        val yearStr = txtYear.text.toString().trim()
        val yearVal = yearStr.toIntOrNull() ?: activeYear.takeIf { it > 0 } ?: 2025

        if (id.isEmpty()) {
            txtId.error = "Requerido"
            txtId.requestFocus()
            Toast.makeText(this, "Por favor ingrese la Cédula / ID", Toast.LENGTH_SHORT).show()
            return
        }
        if (name.isEmpty()) {
            txtName.error = "Requerido"
            txtName.requestFocus()
            Toast.makeText(this, "Por favor ingrese el Nombre", Toast.LENGTH_SHORT).show()
            return
        }
        if (monthVal < 1 || monthVal > 12) {
            Toast.makeText(this, "El mes debe estar entre 1 y 12", Toast.LENGTH_SHORT).show()
            txtMonth.requestFocus()
            return
        }

        val finalYear = if (activeYear > 0) activeYear else yearVal

        lifecycleScope.launch {
            viewModel.syncList()
            val duplicated = viewModel.itemsFlow.first().any {
                it.id == id && it.month == monthVal && it.year == finalYear && it.recordId != currentId
            }
            if (duplicated) {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextDuplicateData), Toast.LENGTH_SHORT).show()
                return@launch
            }

            val session = AppDatabase.getInstance(applicationContext).userSessionDao().getSession()

            val model = DashModel(
                recordId = currentId ?: "",
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                email = email,
                address = address,
                contributionsTotal = total,
                month = monthVal,
                year = finalYear,
                createdBy = session?.userId ?: ""
            )

            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun doDelete() {
        val recordId = currentId
        if (recordId.isNullOrEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(recordId)
                if (success) {
                    Toast.makeText(this@DashCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@DashCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
