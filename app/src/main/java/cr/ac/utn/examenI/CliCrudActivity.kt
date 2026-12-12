package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.domain.model.CliModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.CliViewModel
import kotlinx.coroutines.flow.collectLatest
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
    private lateinit var spnProvince: Spinner
    private lateinit var spnCanton: Spinner
    private lateinit var spnDistrict: Spinner
    private lateinit var chkConsulting: CheckBox
    private lateinit var chkSupport: CheckBox
    private lateinit var chkDev: CheckBox
    private lateinit var chkMaint: CheckBox

    private val viewModel: CliViewModel by viewModels()
    private var currentId: String? = null
    private var currentRecordId: String = ""

    private var provincesList: List<ProvinceEntity> = emptyList()
    private var cantonsList: List<CantonEntity> = emptyList()
    private var districtsList: List<DistrictEntity> = emptyList()

    private var pendingProvince: String = ""
    private var pendingCanton: String = ""
    private var pendingDistrict: String = ""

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
        spnProvince = findViewById(R.id.spnProvince)
        spnCanton = findViewById(R.id.spnCanton)
        spnDistrict = findViewById(R.id.spnDistrict)
        chkConsulting = findViewById(R.id.chkConsulting)
        chkSupport = findViewById(R.id.chkSupport)
        chkDev = findViewById(R.id.chkDev)
        chkMaint = findViewById(R.id.chkMaint)

        setupTerritorySpinners()
        observeRoomCatalogs()

        lifecycleScope.launch {
            viewModel.fetchCatalog()
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        }
    }

    private fun setupTerritorySpinners() {
        spnProvince.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedProvince = provincesList.getOrNull(position) ?: return
                loadCantonsForProvince(selectedProvince.id)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnCanton.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCanton = cantonsList.getOrNull(position) ?: return
                loadDistrictsForCanton(selectedCanton.id)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun observeRoomCatalogs() {
        lifecycleScope.launch {
            viewModel.getProvincesFlow().collectLatest { provinces ->
                provincesList = provinces
                val names = provinces.map { it.name }
                val adapter = ArrayAdapter(this@CliCrudActivity, android.R.layout.simple_spinner_item, names)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnProvince.adapter = adapter
                selectPendingProvinceIfReady()
            }
        }

        lifecycleScope.launch {
            viewModel.servicesCatalogFlow.collectLatest { services ->
                val checkBoxes = listOf(chkConsulting, chkSupport, chkDev, chkMaint)
                if (services.isNotEmpty()) {
                    checkBoxes.forEachIndexed { index, checkBox ->
                        val item = services.getOrNull(index)
                        if (item != null) {
                            checkBox.text = item.description.ifEmpty { item.code }
                            checkBox.visibility = View.VISIBLE
                        } else {
                            checkBox.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }

    private fun loadCantonsForProvince(provinceId: String) {
        lifecycleScope.launch {
            cantonsList = viewModel.getCantonsByProvince(provinceId)
            val names = cantonsList.map { it.name }
            val adapter = ArrayAdapter(this@CliCrudActivity, android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnCanton.adapter = adapter

            if (cantonsList.isEmpty()) {
                districtsList = emptyList()
                spnDistrict.adapter = ArrayAdapter(
                    this@CliCrudActivity,
                    android.R.layout.simple_spinner_item,
                    emptyList<String>()
                )
                return@launch
            }

            if (pendingCanton.isNotEmpty()) {
                val idx = cantonsList.indexOfFirst { it.name.equals(pendingCanton, ignoreCase = true) }
                pendingCanton = ""
                if (idx >= 0) {
                    if (spnCanton.selectedItemPosition == idx) {
                        loadDistrictsForCanton(cantonsList[idx].id)
                    } else {
                        spnCanton.setSelection(idx)
                    }
                    return@launch
                }
            }
            loadDistrictsForCanton(cantonsList.first().id)
        }
    }

    private fun loadDistrictsForCanton(cantonId: String) {
        lifecycleScope.launch {
            districtsList = viewModel.getDistrictsByCanton(cantonId)
            val names = districtsList.map { it.name }
            val adapter = ArrayAdapter(this@CliCrudActivity, android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnDistrict.adapter = adapter

            if (pendingDistrict.isNotEmpty()) {
                val idx = districtsList.indexOfFirst { it.name.equals(pendingDistrict, ignoreCase = true) }
                pendingDistrict = ""
                if (idx >= 0) {
                    spnDistrict.setSelection(idx)
                }
            }
        }
    }

    private fun selectPendingProvinceIfReady() {
        if (pendingProvince.isEmpty() || provincesList.isEmpty()) return
        val idx = provincesList.indexOfFirst { it.name.equals(pendingProvince, ignoreCase = true) }
        pendingProvince = ""
        if (idx >= 0) {
            if (spnProvince.selectedItemPosition == idx) {
                loadCantonsForProvince(provincesList[idx].id)
            } else {
                spnProvince.setSelection(idx)
            }
        }
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            currentRecordId = item.recordId.ifEmpty { item.id }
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

            pendingProvince = item.province
            pendingCanton = item.canton
            pendingDistrict = item.district
            selectPendingProvinceIfReady()

            chkConsulting.isChecked = item.services.contains(chkConsulting.text.toString(), ignoreCase = true) ||
                item.services.contains("Consultoria", ignoreCase = true)
            chkSupport.isChecked = item.services.contains(chkSupport.text.toString(), ignoreCase = true) ||
                item.services.contains("Soporte", ignoreCase = true)
            chkDev.isChecked = item.services.contains(chkDev.text.toString(), ignoreCase = true) ||
                item.services.contains("Desarrollo", ignoreCase = true)
            chkMaint.isChecked = item.services.contains(chkMaint.text.toString(), ignoreCase = true) ||
                item.services.contains("Mantenimiento", ignoreCase = true)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val phone = phoneText.toIntOrNull() ?: 0
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val companyName = txtCompanyName.text.toString().trim()
        val corpId = txtCorporateId.text.toString().trim()
        val province = spnProvince.selectedItem?.toString()?.trim() ?: ""
        val canton = spnCanton.selectedItem?.toString()?.trim() ?: ""
        val district = spnDistrict.selectedItem?.toString()?.trim() ?: ""

        val selectedServices = mutableListOf<String>()
        if (chkConsulting.visibility == View.VISIBLE && chkConsulting.isChecked) {
            selectedServices.add(chkConsulting.text.toString())
        }
        if (chkSupport.visibility == View.VISIBLE && chkSupport.isChecked) {
            selectedServices.add(chkSupport.text.toString())
        }
        if (chkDev.visibility == View.VISIBLE && chkDev.isChecked) {
            selectedServices.add(chkDev.text.toString())
        }
        if (chkMaint.visibility == View.VISIBLE && chkMaint.isChecked) {
            selectedServices.add(chkMaint.text.toString())
        }

        if (id.length !in 9..12 || !id.all { it.isDigit() }) {
            Toast.makeText(this, "La cédula de contacto debe tener entre 9 y 12 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese nombre y apellidos del contacto.", Toast.LENGTH_SHORT).show()
            return
        }

        if (phoneText.length != 8 || !phoneText.all { it.isDigit() }) {
            Toast.makeText(this, "El teléfono debe tener 8 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (email.isEmpty() || !email.contains("@") || !email.contains(".") || email.contains(" ")) {
            Toast.makeText(this, "Por favor ingrese un correo electrónico válido.", Toast.LENGTH_SHORT).show()
            return
        }

        if (address.isEmpty() || companyName.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese dirección y nombre de la empresa.", Toast.LENGTH_SHORT).show()
            return
        }

        if (corpId.length != 10 || !corpId.all { it.isDigit() }) {
            Toast.makeText(this, "La cédula jurídica debe cumplir el formato oficial de 10 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (province.isEmpty() || canton.isEmpty() || district.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar provincia, cantón y distrito.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedServices.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar al menos un servicio contratado.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            if (viewModel.isCorporateIdDuplicate(corpId, currentRecordId)) {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextDuplicateData), Toast.LENGTH_SHORT).show()
                return@launch
            }

            val model = CliModel(
                recordId = currentRecordId,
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

            val dialog = util.showProgressDialog(this@CliCrudActivity, "Guardando...")
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            dialog.dismiss()

            if (success) {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else if (viewModel.lastErrorCode == 409) {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextDuplicateData), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun doDelete() {
        val targetRecordId = currentRecordId.ifEmpty { currentId ?: "" }
        if (targetRecordId.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val dialog = util.showProgressDialog(this@CliCrudActivity, "Eliminando...")
                val success = viewModel.delete(targetRecordId)
                dialog.dismiss()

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
