package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.CliModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.CliViewModel
import kotlinx.coroutines.launch

class CliCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtCompanyName: EditText
    private lateinit var txtCorporateId: EditText
    private lateinit var txtProvince: EditText
    private lateinit var txtCanton: EditText
    private lateinit var txtDistrict: EditText
    private lateinit var chkConsulting: CheckBox
    private lateinit var chkSupport: CheckBox
    private lateinit var chkDev: CheckBox
    private lateinit var chkMaint: CheckBox

    private val viewModel: CliViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cli_crud)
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
        txtCompanyName = findViewById(R.id.txtCompanyName)
        txtCorporateId = findViewById(R.id.txtCorporateId)
        txtProvince = findViewById(R.id.txtProvince)
        txtCanton = findViewById(R.id.txtCanton)
        txtDistrict = findViewById(R.id.txtDistrict)
        chkConsulting = findViewById(R.id.chkConsulting)
        chkSupport = findViewById(R.id.chkSupport)
        chkDev = findViewById(R.id.chkDev)
        chkMaint = findViewById(R.id.chkMaint)

        lifecycleScope.launch {
            viewModel.fetchCatalog()
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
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
            txtCompanyName.setText(item.companyName)
            txtCorporateId.setText(item.corporateId)
            txtProvince.setText(item.province)
            txtCanton.setText(item.canton)
            txtDistrict.setText(item.district)

            chkConsulting.isChecked = item.services.contains("Consultoría") || item.services.contains("Consultoria")
            chkSupport.isChecked = item.services.contains("Soporte")
            chkDev.isChecked = item.services.contains("Desarrollo")
            chkMaint.isChecked = item.services.contains("Mantenimiento")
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
        val companyName = txtCompanyName.text.toString().trim()
        val corpId = txtCorporateId.text.toString().trim()
        val province = txtProvince.text.toString().trim()
        val canton = txtCanton.text.toString().trim()
        val district = txtDistrict.text.toString().trim()

        val selectedServices = mutableListOf<String>()
        if (chkConsulting.isChecked) selectedServices.add("Consultoría")
        if (chkSupport.isChecked) selectedServices.add("Soporte")
        if (chkDev.isChecked) selectedServices.add("Desarrollo")
        if (chkMaint.isChecked) selectedServices.add("Mantenimiento")

        if (id.isEmpty() || companyName.isEmpty() || corpId.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese Cédula, Nombre de Empresa y Cédula Jurídica.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedServices.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar al menos un servicio contratado.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = CliModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            companyName = companyName,
            corporateId = corpId,
            province = province,
            canton = canton,
            district = district,
            services = selectedServices.joinToString(", ")
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@CliCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@CliCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
