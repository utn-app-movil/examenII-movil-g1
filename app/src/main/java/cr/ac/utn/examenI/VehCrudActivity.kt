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
    private val brands = mutableListOf("Tesla", "BYD", "Nissan", "Hyundai")
    private val vehicleTypes = mutableListOf("Sedan", "SUV", "Hatchback")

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

        updateSpinners()

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()
            if (fetched.isNotEmpty()) {
                brands.clear()
                brands.addAll(fetched)
                updateSpinners()
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtChargeDate.setText(util.formatDateTime(LocalDateTime.now()))
        }


    }

    private fun updateSpinners() {
        val adapterBrand = ArrayAdapter(this, android.R.layout.simple_spinner_item, brands)
        adapterBrand.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnBrand.adapter = adapterBrand

        val adapterType = ArrayAdapter(this, android.R.layout.simple_spinner_item, vehicleTypes)
        adapterType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnVehicleType.adapter = adapterType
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
            txtVehicleId.setText(item.plateNumber)
            txtRangeKm.setText(item.rangeKm.toString())
            val posBrand = brands.indexOf(item.status)
            if (posBrand >= 0) spnBrand.setSelection(posBrand)
            txtChargeDate.setText(item.lastMaintenanceDate)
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
        val plate = txtVehicleId.text.toString().trim()
        val range = txtRangeKm.text.toString().toIntOrNull() ?: 0
        val brand = spnBrand.selectedItem?.toString() ?: ""
        val dateTimeStr = txtChargeDate.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || plate.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = VehModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            plateNumber = plate,
            model = "Sedán Eléctrico",
            batteryCapacityKwh = 60.0,
            rangeKm = range,
            status = brand,
            lastMaintenanceDate = dateTimeStr
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@VehCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@VehCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@VehCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@VehCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
