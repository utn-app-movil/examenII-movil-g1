package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.domain.model.RecruModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.RecruViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RecruCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtProvince: EditText
    private lateinit var txtCanton: EditText
    private lateinit var txtDistrict: EditText
    private lateinit var spnVacancy: Spinner
    private lateinit var spnDegree: Spinner
    private lateinit var spnStatus: Spinner
    private lateinit var txtExperienceYears: EditText
    private lateinit var txtDateTime: TextView

    private val viewModel: RecruViewModel by viewModels()
    private var currentId: String? = null
    private var vacancies = emptyList<MasterCatalogEntity>()
    private var degrees = emptyList<MasterCatalogEntity>()
    private var ready = false
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recru_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recru_crud_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.recru_id)
        txtName = findViewById(R.id.recru_name)
        txtFirstName = findViewById(R.id.recru_first_name)
        txtLastName = findViewById(R.id.recru_last_name)
        txtPhone = findViewById(R.id.recru_phone)
        txtEmail = findViewById(R.id.recru_email)
        txtAddress = findViewById(R.id.recru_address)
        txtProvince = findViewById(R.id.recru_province)
        txtCanton = findViewById(R.id.recru_canton)
        txtDistrict = findViewById(R.id.recru_district)
        spnVacancy = findViewById(R.id.recru_vacancy)
        spnDegree = findViewById(R.id.recru_degree)
        spnStatus = findViewById(R.id.recru_status)
        txtExperienceYears = findViewById(R.id.recru_experience)
        txtDateTime = findViewById(R.id.recru_date_time)
        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            try {
                viewModel.fetchCatalog()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(e)
            }
            try {
                vacancies = viewModel.getVacancies()
                degrees = viewModel.getDegrees()
                fillSpinner(spnVacancy, listOf(getString(R.string.recru_select)) + vacancies.map { it.description })
                fillSpinner(spnDegree, listOf(getString(R.string.recru_select)) + degrees.map { it.description })
                fillSpinner(spnStatus, resources.getStringArray(R.array.recru_status_values).toList())
                if (currentId != null) loadExistingData(currentId!!)
                ready = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(e)
            }
            invalidateOptionsMenu()
        }
    }

    private fun fillSpinner(spinner: Spinner, values: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, values)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private suspend fun loadExistingData(id: String) {
        val item = viewModel.getById(id) ?: return
        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(item.phoneNumber)
        txtEmail.setText(item.email)
        val parts = item.address.split(", ", limit = 4)
        if (parts.size >= 3) {
            txtProvince.setText(parts[0])
            txtCanton.setText(parts[1])
            txtDistrict.setText(parts[2])
            txtAddress.setText(parts.getOrNull(3).orEmpty())
        } else {
            txtAddress.setText(item.address)
        }
        spnVacancy.setSelection(vacancies.indexOfFirst { it.description == item.positionApplied } + 1)
        spnDegree.setSelection(degrees.indexOfFirst { it.description == item.degree } + 1)
        spnStatus.setSelection(resources.getStringArray(R.array.recru_status_values).indexOf(item.status).coerceAtLeast(0))
        txtExperienceYears.setText(item.yearsExperience.toString())
        txtDateTime.text = item.interviewDate
    }

    private fun doSave() {
        if (!ready || busy) return
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val province = txtProvince.text.toString().trim()
        val canton = txtCanton.text.toString().trim()
        val district = txtDistrict.text.toString().trim()
        val detail = txtAddress.text.toString().trim()
        val years = txtExperienceYears.text.toString().toIntOrNull()
        val vacancy = vacancies.getOrNull(spnVacancy.selectedItemPosition - 1)
        val degree = degrees.getOrNull(spnDegree.selectedItemPosition - 1)

        if (id.isBlank() || name.isBlank() || firstName.isBlank() || lastName.isBlank() ||
            province.isBlank() || canton.isBlank() || district.isBlank()) {
            showMessage(R.string.recru_required)
            return
        }
        if (!id.matches(Regex("[0-9]{9,12}"))) {
            showMessage(R.string.recru_invalid_id)
            return
        }
        if (!phone.matches(Regex("[0-9]{8}"))) {
            showMessage(R.string.recru_invalid_phone)
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage(R.string.recru_invalid_email)
            return
        }
        if (years == null || years !in 0..60) {
            showMessage(R.string.recru_invalid_experience)
            return
        }
        if (vacancy == null || degree == null) {
            showMessage(R.string.recru_select_catalogs)
            return
        }
        if (vacancy.numericValue == null || degree.numericValue == null ||
            degree.numericValue < vacancy.numericValue) {
            showMessage(R.string.recru_invalid_degree)
            return
        }

        val address = listOf(province, canton, district, detail).filter { it.isNotBlank() }.joinToString(", ")
        if (address.length > 255) {
            showMessage(R.string.recru_invalid_address)
            return
        }
        val model = RecruModel(
            recordId = currentId.orEmpty(), id = id, name = name,
            firstName = firstName, lastName = lastName,
            phone = phone.toInt(), phoneNumber = phone, email = email,
            address = address, positionApplied = vacancy.description,
            yearsExperience = years, degree = degree.description,
            status = spnStatus.selectedItem.toString()
        )

        lifecycleScope.launch {
            busy = true
            try {
                if (viewModel.save(model, currentId == null)) {
                    showMessage(R.string.TextSaveSuccess)
                    finish()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(e)
            } finally {
                busy = false
            }
        }
    }

    private fun doDelete() {
        val id = currentId ?: return
        if (!ready || busy) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                busy = true
                try {
                    if (viewModel.delete(id)) {
                        showMessage(R.string.TextDeleteSuccess)
                        finish()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    showError(e)
                } finally {
                    busy = false
                }
            }
        }
    }

    private fun showMessage(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(e: Exception) {
        android.util.Log.e("RecruCrud", "Request failed", e)
        Toast.makeText(this, e.message ?: getString(R.string.recru_request_failed), Toast.LENGTH_LONG).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.mnu_save)?.isEnabled = ready
        menu.findItem(R.id.mnu_delete)?.isVisible = currentId != null
        menu.findItem(R.id.mnu_delete)?.isEnabled = ready
        return super.onPrepareOptionsMenu(menu)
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
