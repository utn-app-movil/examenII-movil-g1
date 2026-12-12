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
import cr.ac.utn.examenI.domain.model.EnsModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.EnsViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import cr.ac.utn.examenI.data.local.AppDatabase

class EnsCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtPolicyNum: EditText
    private lateinit var spnCompany: Spinner
    private lateinit var spnInsuranceType: Spinner
    private lateinit var txtPremium: EditText
    private lateinit var txtStartDate: EditText
    private lateinit var txtExpirationDate: EditText

    private val viewModel: EnsViewModel by viewModels()
    private var currentId: String? = null
    private val companies = mutableListOf<String>()
    private val insuranceTypes = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ens_crud)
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
        spnCompany = findViewById(R.id.spnCompany)
        spnInsuranceType = findViewById(R.id.spnInsuranceType)
        txtPremium = findViewById(R.id.txtPremium)
        txtStartDate = findViewById(R.id.txtStartDate)
        txtExpirationDate = findViewById(R.id.txtExpirationDate)


        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {

            viewModel.fetchCatalog()

            companies.clear()
            companies.addAll(viewModel.getCompanies())
            updateCompanySpinner()

            insuranceTypes.clear()
            insuranceTypes.addAll(viewModel.getInsuranceTypes())

            val adapterType = ArrayAdapter(
                this@EnsCrudActivity,
                android.R.layout.simple_spinner_item,
                insuranceTypes
            )

            adapterType.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spnInsuranceType.adapter = adapterType

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            } else {
                txtStartDate.setText(
                    util.formatDate(LocalDate.now())
                )

                txtExpirationDate.setText(
                    util.formatDate(LocalDate.now().plusYears(1))
                )
            }
        }


    }

    private fun updateCompanySpinner() {
        val adapterComp = ArrayAdapter(this, android.R.layout.simple_spinner_item, companies)
        adapterComp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnCompany.adapter = adapterComp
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
            txtPolicyNum.setText(item.policyNum)
            val posComp = companies.indexOf(item.company)
            if (posComp >= 0) spnCompany.setSelection(posComp)
            val posType = insuranceTypes.indexOf(item.insuranceType)
            if (posType >= 0) spnInsuranceType.setSelection(posType)
            txtPremium.setText(item.premium.toString())
            txtStartDate.setText(item.startDate)
            txtExpirationDate.setText(item.expirationDate)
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
        val policyNum = txtPolicyNum.text.toString().trim()
        val company = spnCompany.selectedItem?.toString() ?: ""
        val insuranceType = spnInsuranceType.selectedItem?.toString() ?: ""
        val premium = txtPremium.text.toString().trim().toDoubleOrNull()

        if (premium == null || premium <= 0) {
            Toast.makeText(
                this,
                "Ingrese una prima válida.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val startDateStr = txtStartDate.text.toString().trim()
        val expirationDateStr = txtExpirationDate.text.toString().trim()

        if (id.isEmpty() || policyNum.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese Cédula y Número de Póliza.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        val start = util.parseStringToDateModern(startDateStr)
        val exp = util.parseStringToDateModern(expirationDateStr)
        if (start != null && exp != null && !exp.isAfter(start)) {
            Toast.makeText(
                this,
                "La fecha de vencimiento debe ser posterior a la fecha de inicio.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val model = EnsModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            policyNum = policyNum,
            company = company,
            insuranceType = insuranceType,
            premium = premium,
            startDate = startDateStr,
            expirationDate = expirationDateStr
        )

        lifecycleScope.launch {

            val db = AppDatabase.getInstance(
                this@EnsCrudActivity
            )

            val session = db.userSessionDao().getSession()

            if (session == null || session.userId.isBlank()) {
                Toast.makeText(
                    this@EnsCrudActivity,
                    "No se encontró la sesión del usuario.",
                    Toast.LENGTH_SHORT
                ).show()

                return@launch
            }

            val modelToSave = model.copy(
                recordId = currentId ?: "",
                createdBy = session.userId
            )

            val success = viewModel.save(
                modelToSave,
                currentId.isNullOrEmpty()
            )

            if (success) {
                Toast.makeText(
                    this@EnsCrudActivity,
                    getString(R.string.TextSaveSuccess),
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {
                Toast.makeText(
                    this@EnsCrudActivity,
                    viewModel.getErrorMessage(),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun doDelete() {
        val id = currentId ?: return

        if (id.isBlank()) return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {
            lifecycleScope.launch {

                val success = viewModel.delete(id)

                if (success) {
                    Toast.makeText(
                        this@EnsCrudActivity,
                        getString(R.string.TextDeleteSuccess),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {
                    Toast.makeText(
                        this@EnsCrudActivity,
                        getString(R.string.TextDeleteError),
                        Toast.LENGTH_SHORT
                    ).show()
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
