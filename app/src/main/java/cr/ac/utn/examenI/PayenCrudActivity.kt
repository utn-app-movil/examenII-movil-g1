package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Patterns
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
import com.google.gson.JsonParser
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.repository.PayenRepository
import cr.ac.utn.examenI.domain.model.PayenModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.PayenViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PayenCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtPolicyNum: EditText
    private lateinit var spnInsurer: Spinner
    private lateinit var txtPremium: EditText
    private lateinit var txtCoverage: EditText

    private val viewModel: PayenViewModel by viewModels()
    private var currentRecordId: String? = null
    private var insurerCodes = listOf<String>()
    private var minCoverage = mapOf<String, Double>()
    private var minPremium = mapOf<String, Double>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payen_crud)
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
        txtPolicyNum = findViewById(R.id.txtPolicyNum)
        spnInsurer = findViewById(R.id.spnInsurer)
        txtPremium = findViewById(R.id.txtPremium)
        txtCoverage = findViewById(R.id.txtCoverage)

        currentRecordId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            viewModel.fetchCatalog()
            loadCatalog()
            if (!currentRecordId.isNullOrEmpty()) loadExistingData(currentRecordId!!)
        }
    }

    private suspend fun loadCatalog() {
        val dao = AppDatabase.getInstance(this).masterCatalogDao()
        val insurers = dao.getByCategory(PayenRepository.CATEGORY_INSURER)
        insurerCodes = insurers.map { it.code.removePrefix("${PayenRepository.CATEGORY_INSURER}_") }
        val labels = insurers.mapIndexed { i, it -> "${insurerCodes[i]} - ${it.description}" }
        minCoverage = dao.getByCategory(PayenRepository.CATEGORY_MIN_COVERAGE).associate { it.description to (it.numericValue ?: 0.0) }
        minPremium = dao.getByCategory(PayenRepository.CATEGORY_MIN_PREMIUM).associate { it.description to (it.numericValue ?: 0.0) }
        spnInsurer.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId) ?: return
        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtPolicyNum.setText(item.policyNumber)
        spnInsurer.setSelection(insurerCodes.indexOf(item.insurer).coerceAtLeast(0))
        txtPremium.setText(item.premium.toString())
        txtCoverage.setText(item.coverage.toString())
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim().toIntOrNull()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val policyNum = txtPolicyNum.text.toString().trim()
        val insurer = insurerCodes.getOrNull(spnInsurer.selectedItemPosition)
        val premium = txtPremium.text.toString().trim().toDoubleOrNull()
        val coverage = txtCoverage.text.toString().trim().toDoubleOrNull()

        if (id.isEmpty() || name.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || phone == null ||
            email.isEmpty() || address.isEmpty() || policyNum.isEmpty() || insurer == null || premium == null || coverage == null) {
            toast(getString(R.string.payen_error_required))
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast(getString(R.string.payen_error_email))
            return
        }
        if (premium >= coverage) {
            toast(getString(R.string.payen_error_premium_coverage))
            return
        }
        val minPrem = minPremium[insurer] ?: 0.0
        if (premium < minPrem) {
            toast(getString(R.string.payen_error_min_premium, minPrem.toString()))
            return
        }
        val minCov = minCoverage[insurer] ?: 0.0
        if (coverage < minCov) {
            toast(getString(R.string.payen_error_min_coverage, minCov.toString()))
            return
        }

        lifecycleScope.launch {
            val session = AppDatabase.getInstance(this@PayenCrudActivity).userSessionDao().getSession()
            if (session == null) {
                toast(getString(R.string.payen_error_session))
                return@launch
            }
            val isDuplicate = viewModel.itemsFlow.first().any {
                it.policyNumber.equals(policyNum, ignoreCase = true) && it.recordId != currentRecordId
            }
            if (isDuplicate) {
                toast(getString(R.string.payen_error_duplicate_policy))
                return@launch
            }

            val model = PayenModel(
                recordId = currentRecordId.orEmpty(),
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                email = email,
                address = address,
                policyNumber = policyNum,
                insurer = insurer,
                premium = premium,
                coverage = coverage,
                createdBy = session.userId
            )
            try {
                viewModel.save(model, currentRecordId.isNullOrEmpty())
                toast(getString(R.string.TextSaveSuccess))
                finish()
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun doDelete() {
        val recordId = currentRecordId
        if (recordId.isNullOrEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                try {
                    viewModel.delete(recordId)
                    toast(getString(R.string.TextDeleteSuccess))
                    finish()
                } catch (e: Exception) {
                    showError(e)
                }
            }
        }
    }

    private fun showError(e: Exception) {
        val raw = e.message.orEmpty()
        val message = runCatching { JsonParser.parseString(raw).asJsonObject.get("message").asString }.getOrDefault(raw)
        if (raw.contains("POLICY_NUMBER_DUPLICATE")) {
            toast(getString(R.string.payen_error_duplicate_policy))
        } else {
            toast(getString(R.string.payen_error_server, message))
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