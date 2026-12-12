package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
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
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.remote.catalog.RentPropertyDto
import cr.ac.utn.examenI.domain.model.RentModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.RentViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

class RentCrudActivity : AppCompatActivity() {

    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnProvince: Spinner
    private lateinit var spnCanton: Spinner
    private lateinit var spnDistrict: Spinner
    private lateinit var spnProperty: Spinner
    private lateinit var txtMonthlyRent: EditText
    private lateinit var txtDeposit: EditText
    private lateinit var txtStartDate: EditText
    private lateinit var txtEndDate: EditText

    private val viewModel: RentViewModel by viewModels()

    private var currentRecordId: String? = null
    private var existingModel: RentModel? = null

    private var provincesList: List<ProvinceEntity> = emptyList()
    private var cantonsList: List<CantonEntity> = emptyList()
    private var districtsList: List<DistrictEntity> = emptyList()
    private var allPropertiesList: List<RentPropertyDto> = emptyList()
    private var displayedPropertiesList: List<RentPropertyDto> = emptyList()

    private var pendingProvinceName: String? = null
    private var pendingCantonName: String? = null
    private var pendingDistrictName: String? = null
    private var pendingPropertyCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rent_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupCascadeListeners()
        setDefaultDates()

        currentRecordId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            viewModel.fetchCatalog()
            allPropertiesList = viewModel.getProperties()

            if (!currentRecordId.isNullOrEmpty()) {
                val item = viewModel.getById(currentRecordId!!)
                if (item != null) {
                    existingModel = item
                    fillFormFields(item)
                    pendingProvinceName = item.province
                    pendingCantonName = item.canton
                    pendingDistrictName = item.district
                    pendingPropertyCode = item.propertyCode
                }
            }

            loadProvinces()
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
        spnProvince = findViewById(R.id.spnProvince)
        spnCanton = findViewById(R.id.spnCanton)
        spnDistrict = findViewById(R.id.spnDistrict)
        spnProperty = findViewById(R.id.spnProperty)
        txtMonthlyRent = findViewById(R.id.txtMonthlyRent)
        txtDeposit = findViewById(R.id.txtDeposit)
        txtStartDate = findViewById(R.id.txtStartDate)
        txtEndDate = findViewById(R.id.txtEndDate)
    }

    private fun setDefaultDates() {
        val today = LocalDate.now()
        txtStartDate.setText(util.formatDate(today))
        txtEndDate.setText(util.formatDate(today.plusYears(1)))
    }

    private fun fillFormFields(item: RentModel) {
        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtMonthlyRent.setText(item.monthlyRent.toString())
        txtDeposit.setText(item.deposit.toString())
        if (item.startDate.isNotBlank()) txtStartDate.setText(item.startDate)
        if (item.endDate.isNotBlank()) txtEndDate.setText(item.endDate)
    }

    private fun setupCascadeListeners() {
        spnProvince.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedProvince = provincesList.getOrNull(position) ?: return
                lifecycleScope.launch {
                    loadCantons(selectedProvince.id)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnCanton.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCanton = cantonsList.getOrNull(position) ?: return
                lifecycleScope.launch {
                    loadDistricts(selectedCanton.id)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnDistrict.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updatePropertiesSpinner()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private suspend fun loadProvinces() {
        provincesList = viewModel.getProvinces()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            provincesList.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnProvince.adapter = adapter

        pendingProvinceName?.let { targetName ->
            val idx = provincesList.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
            if (idx >= 0) {
                spnProvince.setSelection(idx)
            }
            pendingProvinceName = null
        }
    }

    private suspend fun loadCantons(provinceId: String) {
        cantonsList = viewModel.getCantonsByProvince(provinceId)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cantonsList.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnCanton.adapter = adapter

        pendingCantonName?.let { targetName ->
            val idx = cantonsList.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
            if (idx >= 0) {
                spnCanton.setSelection(idx)
            }
            pendingCantonName = null
        }
    }

    private suspend fun loadDistricts(cantonId: String) {
        districtsList = viewModel.getDistrictsByCanton(cantonId)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            districtsList.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnDistrict.adapter = adapter

        pendingDistrictName?.let { targetName ->
            val idx = districtsList.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
            if (idx >= 0) {
                spnDistrict.setSelection(idx)
            }
            pendingDistrictName = null
        }

        updatePropertiesSpinner()
    }

    private fun updatePropertiesSpinner() {
        val selectedProvince = provincesList.getOrNull(spnProvince.selectedItemPosition)?.name.orEmpty()
        val selectedCanton = cantonsList.getOrNull(spnCanton.selectedItemPosition)?.name.orEmpty()

        val filteredByLocation = allPropertiesList.filter { prop ->
            prop.province.equals(selectedProvince, ignoreCase = true) &&
                    prop.canton.equals(selectedCanton, ignoreCase = true)
        }

        displayedPropertiesList = filteredByLocation.ifEmpty { allPropertiesList }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            displayedPropertiesList.map { it.toDisplayLabel() }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnProperty.adapter = adapter

        pendingPropertyCode?.let { targetCode ->
            val idx = displayedPropertiesList.indexOfFirst { it.code.equals(targetCode, ignoreCase = true) }
            if (idx >= 0) {
                spnProperty.setSelection(idx)
            }
            pendingPropertyCode = null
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
        val monthlyRent = txtMonthlyRent.text.toString().toDoubleOrNull() ?: 0.0
        val deposit = txtDeposit.text.toString().toDoubleOrNull() ?: 0.0
        val startDate = txtStartDate.text.toString().trim()
        val endDate = txtEndDate.text.toString().trim()

        val provinceName = provincesList.getOrNull(spnProvince.selectedItemPosition)?.name.orEmpty()
        val cantonName = cantonsList.getOrNull(spnCanton.selectedItemPosition)?.name.orEmpty()
        val districtName = districtsList.getOrNull(spnDistrict.selectedItemPosition)?.name.orEmpty()
        val propertyCode = displayedPropertiesList.getOrNull(spnProperty.selectedItemPosition)?.code.orEmpty()

        if (id.isEmpty() || name.isEmpty() || firstName.isEmpty() || propertyCode.isEmpty() ||
            provinceName.isEmpty() || cantonName.isEmpty() || districtName.isEmpty() ||
            monthlyRent <= 0.0 || startDate.isEmpty() || endDate.isEmpty()
        ) {
            Toast.makeText(this, "Please complete all required fields.", Toast.LENGTH_SHORT).show()
            return
        }

        val isNew = currentRecordId.isNullOrEmpty()

        lifecycleScope.launch {
            if (isNew && viewModel.existsDuplicate(id, currentRecordId)) {
                Toast.makeText(
                    this@RentCrudActivity,
                    getString(R.string.TextDuplicateData),
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val model = RentModel(
                recordId = existingModel?.recordId ?: "",
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                email = email,
                address = address,
                propertyCode = propertyCode,
                province = provinceName,
                canton = cantonName,
                district = districtName,
                monthlyRent = monthlyRent,
                deposit = deposit,
                startDate = startDate,
                endDate = endDate,
                createdBy = existingModel?.createdBy.orEmpty()
            )

            val success = viewModel.save(model, isNew)
            if (success) {
                Toast.makeText(
                    this@RentCrudActivity,
                    getString(R.string.TextSaveSuccess),
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            } else {
                Toast.makeText(
                    this@RentCrudActivity,
                    getString(R.string.TextSaveError),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun doDelete() {
        val targetId = existingModel?.recordId?.ifBlank { txtId.text.toString().trim() }
            ?: txtId.text.toString().trim()
        if (targetId.isEmpty()) return

        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(targetId)
                if (success) {
                    Toast.makeText(
                        this@RentCrudActivity,
                        getString(R.string.TextDeleteSuccess),
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@RentCrudActivity,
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
            R.id.mnu_save -> {
                doSave()
                true
            }
            R.id.mnu_delete -> {
                doDelete()
                true
            }
            R.id.mnu_cancel -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}