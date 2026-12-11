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
import cr.ac.utn.examenI.domain.model.ShipModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ShipViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ShipCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtContainerNum: EditText
    private lateinit var spnContainerType: Spinner
    private lateinit var txtTemp: EditText
    private lateinit var txtWeight: EditText
    private lateinit var spnProduct: Spinner
    private lateinit var txtDateTime: EditText

    private val viewModel: ShipViewModel by viewModels()
    private var currentId: String? = null
    private val containerTypes = mutableListOf("Húmedo", "Seco")
    private val products = mutableListOf("Banano", "Piña", "Café", "Médico")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ship_crud)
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
        txtContainerNum = findViewById(R.id.txtContainerNum)
        spnContainerType = findViewById(R.id.spnContainerType)
        txtTemp = findViewById(R.id.txtTemp)
        txtWeight = findViewById(R.id.txtWeight)
        spnProduct = findViewById(R.id.spnProduct)
        txtDateTime = findViewById(R.id.txtDateTime)

        updateSpinners()

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()
            if (fetched.isNotEmpty()) {
                containerTypes.clear()
                containerTypes.addAll(fetched)
                updateSpinners()
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
        }


    }

    private fun updateSpinners() {
        val adapterType = ArrayAdapter(this, android.R.layout.simple_spinner_item, containerTypes)
        adapterType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnContainerType.adapter = adapterType

        val adapterProd = ArrayAdapter(this, android.R.layout.simple_spinner_item, products)
        adapterProd.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnProduct.adapter = adapterProd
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
            txtContainerNum.setText(item.trackingNumber)
            val posType = containerTypes.indexOf(item.status)
            if (posType >= 0) spnContainerType.setSelection(posType)
            txtWeight.setText(item.weightKg.toString())
            txtDateTime.setText(item.estimatedDelivery)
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
        val containerNum = txtContainerNum.text.toString().trim().uppercase()
        val weight = txtWeight.text.toString().toDoubleOrNull() ?: 0.0
        val containerType = spnContainerType.selectedItem?.toString() ?: ""
        val product = spnProduct.selectedItem?.toString() ?: ""
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || containerNum.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = ShipModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            trackingNumber = containerNum,
            province = "San José",
            canton = "San José Central",
            district = "Carmen",
            weightKg = weight,
            shippingCost = weight * 15.0,
            status = containerType,
            estimatedDelivery = dateTimeStr
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@ShipCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@ShipCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@ShipCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ShipCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
