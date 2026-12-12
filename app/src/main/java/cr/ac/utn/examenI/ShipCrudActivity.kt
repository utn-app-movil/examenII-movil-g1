package cr.ac.utn.examenI

import android.os.Bundle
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

    private val containerTypes = mutableListOf<String>()
    private val products = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ship_crud)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ship_crud_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        txtId = findViewById(R.id.ship_txtId)
        txtName = findViewById(R.id.ship_txtName)
        txtFirstName = findViewById(R.id.ship_txtFirstName)
        txtLastName = findViewById(R.id.ship_txtLastName)
        txtPhone = findViewById(R.id.ship_txtPhone)
        txtEmail = findViewById(R.id.ship_txtEmail)
        txtAddress = findViewById(R.id.ship_txtAddress)
        txtContainerNum = findViewById(R.id.ship_txtContainerNum)
        spnContainerType = findViewById(R.id.ship_spnContainerType)
        txtTemp = findViewById(R.id.ship_txtTemp)
        txtWeight = findViewById(R.id.ship_txtWeight)
        spnProduct = findViewById(R.id.ship_spnProduct)
        txtDateTime = findViewById(R.id.ship_txtDateTime)

        currentId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            val fetchedTypes = viewModel.fetchCatalog()
            val fetchedProducts = viewModel.getProducts()

            containerTypes.clear()
            containerTypes.addAll(fetchedTypes)

            products.clear()
            products.addAll(fetchedProducts)

            updateSpinners()

            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            } else {
                txtDateTime.setText(
                    util.formatDateTime(LocalDateTime.now())
                )
            }
        }
    }

    private fun updateSpinners() {
        val adapterType = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            containerTypes
        )

        adapterType.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnContainerType.adapter = adapterType

        val adapterProd = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            products
        )

        adapterProd.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnProduct.adapter = adapterProd
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id)

            if (item == null) {
                Toast.makeText(
                    this@ShipCrudActivity,
                    getString(R.string.TextDataNoFound),
                    Toast.LENGTH_SHORT
                ).show()

                finish()
                return@launch
            }

            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)

            txtPhone.setText(
                if (item.phone > 0) item.phone.toString() else ""
            )

            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtContainerNum.setText(item.containerNum)

            val posType = containerTypes.indexOf(item.containerType)

            if (posType >= 0) {
                spnContainerType.setSelection(posType)
            }

            val posProduct = products.indexOf(item.product)

            if (posProduct >= 0) {
                spnProduct.setSelection(posProduct)
            }

            txtTemp.setText(item.temp.toString())
            txtWeight.setText(item.weight.toString())
            txtDateTime.setText(item.dateTime)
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
        val temp = txtTemp.text.toString().toDoubleOrNull()
        val weight = txtWeight.text.toString().toDoubleOrNull()
        val containerType = spnContainerType.selectedItem?.toString() ?: ""
        val product = spnProduct.selectedItem?.toString() ?: ""
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() ||
            firstName.isEmpty() || lastName.isEmpty() ||
            phone <= 0 || email.isEmpty() ||
            address.isEmpty() || containerNum.isEmpty() ||
            containerType.isEmpty() || product.isEmpty() ||
            dateTimeStr.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Por favor complete los campos requeridos.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (!id.matches(Regex("[0-9]{9,12}"))) {
            txtId.error = "La identificación debe tener de 9 a 12 dígitos."
            return
        }

        if (!containerNum.matches(Regex("CONT-[0-9]{6}"))) {
            txtContainerNum.error = "Ingrese el número con formato CONT-123456."
            return
        }

        if (temp == null || !temp.isFinite()) {
            txtTemp.error = "Ingrese una temperatura válida."
            return
        }

        if (weight == null || !weight.isFinite() || weight <= 0) {
            txtWeight.error = "Ingrese un peso válido."
            return
        }

        val dateTime = util.parseStringToDateTimeModern(dateTimeStr)

        if (dateTime == null) {
            txtDateTime.error = "Ingrese una fecha y hora válida."
            return
        }

        if (dateTime.isAfter(LocalDateTime.now())) {
            txtDateTime.error = "La fecha y hora no pueden ser posteriores a las actuales."
            return
        }

        val model = ShipModel(
            recordId = currentId ?: "",
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            containerNum = containerNum,
            containerType = containerType,
            temp = temp,
            weight = weight,
            product = product,
            dateTime = util.formatDateTime(dateTime)
        )

        lifecycleScope.launch {
            val exists = viewModel.existsContainer(containerNum, currentId)

            if (exists == null) {
                Toast.makeText(
                    this@ShipCrudActivity,
                    "No se pudo verificar el número de contenedor.",
                    Toast.LENGTH_SHORT
                ).show()

                return@launch
            }

            if (exists) {
                txtContainerNum.error = getString(R.string.TextDuplicateData)
                txtContainerNum.requestFocus()
                return@launch
            }

            val success = viewModel.save(
                model,
                currentId.isNullOrEmpty()
            )

            if (success) {
                Toast.makeText(
                    this@ShipCrudActivity,
                    getString(R.string.TextSaveSuccess),
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            } else {
                Toast.makeText(
                    this@ShipCrudActivity,
                    getString(R.string.TextSaveError),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun doDelete() {
        val id = currentId ?: return

        if (id.isEmpty()) return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)

                if (success) {
                    Toast.makeText(
                        this@ShipCrudActivity,
                        getString(R.string.TextDeleteSuccess),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                } else {
                    Toast.makeText(
                        this@ShipCrudActivity,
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
