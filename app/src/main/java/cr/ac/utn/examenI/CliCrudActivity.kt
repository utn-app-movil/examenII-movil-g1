package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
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
import cr.ac.utn.examenI.data.local.MasterCatalogEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.domain.model.CliModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.CliViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.Normalizer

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
    private lateinit var cliLlServices: LinearLayout

    private val viewModel: CliViewModel by viewModels()
    private var currentId: String? = null
    private var currentRecordId: String = ""

    private var provincesList: List<ProvinceEntity> = emptyList()
    private var cantonsList: List<CantonEntity> = emptyList()
    private var districtsList: List<DistrictEntity> = emptyList()
    private val serviceCheckBoxes = mutableListOf<CheckBox>()

    private var pendingProvince: String? = null
    private var pendingCanton: String? = null
    private var pendingDistrict: String? = null
    private var pendingServices: Set<String> = emptySet()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cli_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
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

    private fun bindViews() {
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
        cliLlServices = findViewById(R.id.cli_llServices)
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
                val adapter = ArrayAdapter(
                    this@CliCrudActivity,
                    android.R.layout.simple_spinner_item,
                    names
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnProvince.adapter = adapter
                selectPendingProvinceIfReady()
            }
        }

        lifecycleScope.launch {
            viewModel.servicesCatalogFlow.collectLatest { services ->
                renderServiceCheckBoxes(services)
            }
        }
    }

    private fun loadCantonsForProvince(provinceId: String) {
        lifecycleScope.launch {
            cantonsList = viewModel.getCantonsByProvince(provinceId)
            val names = cantonsList.map { it.name }
            val adapter = ArrayAdapter(
                this@CliCrudActivity,
                android.R.layout.simple_spinner_item,
                names
            )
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

            val target = pendingCanton
            if (!target.isNullOrEmpty()) {
                val idx = cantonsList.indexOfFirst { normalizeText(it.name) == normalizeText(target) }
                pendingCanton = null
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
            val adapter = ArrayAdapter(
                this@CliCrudActivity,
                android.R.layout.simple_spinner_item,
                names
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnDistrict.adapter = adapter

            val target = pendingDistrict
            if (!target.isNullOrEmpty()) {
                val idx = districtsList.indexOfFirst { normalizeText(it.name) == normalizeText(target) }
                pendingDistrict = null
                if (idx >= 0) {
                    spnDistrict.setSelection(idx)
                }
            }
        }
    }

    private fun selectPendingProvinceIfReady() {
        val target = pendingProvince ?: return
        if (provincesList.isEmpty()) return
        val idx = provincesList.indexOfFirst { normalizeText(it.name) == normalizeText(target) }
        pendingProvince = null
        if (idx >= 0) {
            if (spnProvince.selectedItemPosition == idx) {
                loadCantonsForProvince(provincesList[idx].id)
            } else {
                spnProvince.setSelection(idx)
            }
        }
    }

    private fun renderServiceCheckBoxes(services: List<MasterCatalogEntity>) {
        val currentlyChecked = serviceCheckBoxes
            .filter { it.isChecked }
            .map { normalizeText(it.text.toString()) }
            .toSet()
        val desiredChecked = if (pendingServices.isNotEmpty()) {
            pendingServices.map { normalizeText(it) }.toSet()
        } else {
            currentlyChecked
        }

        cliLlServices.removeAllViews()
        serviceCheckBoxes.clear()

        services.forEach { service ->
            val serviceName = service.description.ifEmpty { service.code }
            val checkBox = CheckBox(this).apply {
                text = serviceName
                isChecked = desiredChecked.contains(normalizeText(serviceName))
            }
            cliLlServices.addView(checkBox)
            serviceCheckBoxes.add(checkBox)
        }
        if (services.isNotEmpty() && pendingServices.isNotEmpty()) {
            pendingServices = emptySet()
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
            txtPhone.setText(if (item.phone > 0) item.phone.toString().padStart(8, '0') else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtCompanyName.setText(item.companyName)
            txtCorporateId.setText(item.corporateId)

            pendingProvince = item.province
            pendingCanton = item.canton
            pendingDistrict = item.district
            selectPendingProvinceIfReady()

            pendingServices = item.services
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

            if (serviceCheckBoxes.isNotEmpty()) {
                val normalized = pendingServices.map { normalizeText(it) }.toSet()
                serviceCheckBoxes.forEach { cb ->
                    cb.isChecked = normalized.contains(normalizeText(cb.text.toString()))
                }
                pendingServices = emptySet()
            }

            invalidateOptionsMenu()
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val companyName = txtCompanyName.text.toString().trim()
        val corpId = txtCorporateId.text.toString().trim()
        val province = spnProvince.selectedItem?.toString()?.trim() ?: ""
        val canton = spnCanton.selectedItem?.toString()?.trim() ?: ""
        val district = spnDistrict.selectedItem?.toString()?.trim() ?: ""

        val selectedServices = serviceCheckBoxes
            .filter { it.isChecked }
            .map { it.text.toString().trim() }

        if (!id.matches(Regex("^\\d{9,12}$"))) {
            Toast.makeText(this, "La cédula de contacto debe tener entre 9 y 12 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese nombre y apellidos del contacto.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!phoneText.matches(Regex("^\\d{8}$"))) {
            Toast.makeText(this, "El teléfono debe tener exactamente 8 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Por favor ingrese un correo electrónico válido.", Toast.LENGTH_SHORT).show()
            return
        }

        if (address.isEmpty() || companyName.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese dirección y nombre de la empresa.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!corpId.matches(Regex("^\\d{10}$"))) {
            Toast.makeText(this, "La cédula jurídica debe cumplir el formato oficial de 10 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (province.isEmpty() || canton.isEmpty() || district.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar provincia, cantón y distrito desde el catálogo.", Toast.LENGTH_SHORT).show()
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
                phone = phoneText.toIntOrNull() ?: 0,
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
            val success = try {
                viewModel.save(model, currentId.isNullOrEmpty())
            } finally {
                dialog.dismiss()
            }

            if (success) {
                Toast.makeText(this@CliCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val msg = viewModel.lastErrorMessage ?: getString(R.string.TextSaveError)
                Toast.makeText(this@CliCrudActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun doDelete() {
        val targetRecordId = currentRecordId.ifEmpty { currentId ?: "" }
        if (targetRecordId.isEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val dialog = util.showProgressDialog(this@CliCrudActivity, "Eliminando...")
                val success = try {
                    viewModel.delete(targetRecordId)
                } finally {
                    dialog.dismiss()
                }
                if (success) {
                    Toast.makeText(this@CliCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val msg = viewModel.lastErrorMessage ?: getString(R.string.TextDeleteError)
                    Toast.makeText(this@CliCrudActivity, msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun normalizeText(input: String): String {
        val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.mnu_delete)?.isVisible = !currentId.isNullOrEmpty()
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
