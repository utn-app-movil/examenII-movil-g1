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
import cr.ac.utn.examenI.domain.model.VehModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.VehViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class VehCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtVehicleId: EditText
    private lateinit var txtRangeKm: EditText
    private lateinit var txtInitialBattery: EditText
    private lateinit var txtFinalBattery: EditText
    private lateinit var spnBrand: Spinner
    private lateinit var spnVehicleType: Spinner
    private lateinit var txtChargeDate: EditText

    private val viewModel: VehViewModel by viewModels()
    private var currentId: String? = null
    private var brands = listOf<String>()
    private var vehicleTypes = listOf<String>()
    private var isSaving = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_veh_crud)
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
        txtVehicleId = findViewById(R.id.txtVehicleId)
        txtRangeKm = findViewById(R.id.txtRangeKm)
        txtInitialBattery = findViewById(R.id.txtInitialBattery)
        txtFinalBattery = findViewById(R.id.txtFinalBattery)
        spnBrand = findViewById(R.id.spnBrand)
        spnVehicleType = findViewById(R.id.spnVehicleType)
        txtChargeDate = findViewById(R.id.txtChargeDate)

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            loadCatalogs()
            val recordId = currentId
            if (recordId.isNullOrEmpty()) {
                txtChargeDate.setText(util.formatDateTime(LocalDateTime.now()))
            } else {
                loadExistingData(recordId)
            }
        }
    }

    // The catalogs were downloaded from the API in VehListActivity; here they are read from Room.
    private suspend fun loadCatalogs() {
        brands = viewModel.getBrands()
        vehicleTypes = viewModel.getVehicleTypes()
        spnBrand.adapter = createAdapter(brands)
        spnVehicleType.adapter = createAdapter(vehicleTypes)
        if (brands.isEmpty() || vehicleTypes.isEmpty()) {
            showMessage(getString(R.string.veh_catalog_empty))
        }
    }

    private fun createAdapter(items: List<String>): ArrayAdapter<String> {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return adapter
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId)
        if (item == null) {
            showMessage(getString(R.string.veh_record_not_found))
            finish()
            return
        }
        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtVehicleId.setText(item.vehicleId)
        txtRangeKm.setText(item.rangeKm.toString())
        txtInitialBattery.setText(item.initialBattery.toString())
        txtFinalBattery.setText(item.finalBattery.toString())
        val brandPosition = brands.indexOf(item.brand)
        if (brandPosition >= 0) spnBrand.setSelection(brandPosition)
        val vehicleTypePosition = vehicleTypes.indexOf(item.vehicleType)
        if (vehicleTypePosition >= 0) spnVehicleType.setSelection(vehicleTypePosition)
        txtChargeDate.setText(item.chargeDate)
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val vehicleId = txtVehicleId.text.toString().trim()
        val rangeKm = txtRangeKm.text.toString().toDoubleOrNull()
        val initialBattery = txtInitialBattery.text.toString().toDoubleOrNull()
        val finalBattery = txtFinalBattery.text.toString().toDoubleOrNull()
        val brand = spnBrand.selectedItem?.toString() ?: ""
        val vehicleType = spnVehicleType.selectedItem?.toString() ?: ""
        val chargeDate = txtChargeDate.text.toString().trim()
        val chargeDateTime = util.parseStringToDateTimeModern(chargeDate)

        val requiredValues = listOf(id, name, firstName, lastName, phone, email, address, vehicleId, brand, vehicleType, chargeDate)
        if (requiredValues.any { it.isEmpty() } || rangeKm == null || initialBattery == null || finalBattery == null) {
            showMessage(getString(R.string.veh_required_fields))
            return
        }
        if (!id.matches(Regex("\\d{9,12}"))) {
            showMessage(getString(R.string.veh_invalid_id))
            return
        }
        if (!phone.matches(Regex("\\d{8}"))) {
            showMessage(getString(R.string.veh_invalid_phone))
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage(getString(R.string.veh_invalid_email))
            return
        }
        if (rangeKm <= 0) {
            showMessage(getString(R.string.veh_invalid_range))
            return
        }
        if (initialBattery !in 0.0..100.0 || finalBattery !in 0.0..100.0) {
            showMessage(getString(R.string.veh_invalid_battery))
            return
        }
        if (finalBattery <= initialBattery) {
            showMessage(getString(R.string.veh_invalid_battery_levels))
            return
        }
        if (chargeDateTime == null) {
            showMessage(getString(R.string.veh_invalid_date))
            return
        }
        if (chargeDateTime.isAfter(LocalDateTime.now())) {
            showMessage(getString(R.string.veh_future_date))
            return
        }

        val model = VehModel(
            recordId = currentId ?: "",
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone.toInt(),
            email = email,
            address = address,
            vehicleId = vehicleId,
            rangeKm = rangeKm,
            initialBattery = initialBattery,
            finalBattery = finalBattery,
            brand = brand,
            vehicleType = vehicleType,
            chargeDate = util.formatDateTime(chargeDateTime)
        )

        if (isSaving) return
        isSaving = true
        lifecycleScope.launch {
            viewModel.saveRecord(model, currentId.isNullOrEmpty())
                .onSuccess {
                    showMessage(getString(R.string.TextSaveSuccess))
                    finish()
                }
                .onFailure { error ->
                    isSaving = false
                    showMessage(error.message ?: getString(R.string.TextSaveError))
                }
        }
    }

    private fun doDelete() {
        val recordId = currentId
        if (recordId.isNullOrEmpty()) {
            showMessage(getString(R.string.veh_delete_new_record))
            return
        }
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                viewModel.deleteRecord(recordId)
                    .onSuccess {
                        showMessage(getString(R.string.TextDeleteSuccess))
                        finish()
                    }
                    .onFailure { error ->
                        showMessage(error.message ?: getString(R.string.TextDeleteError))
                    }
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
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
