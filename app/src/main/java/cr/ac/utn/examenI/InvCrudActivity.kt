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
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.InvModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.InvViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class InvCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtProductCode: EditText
    private lateinit var txtProductName: EditText
    private lateinit var txtQuantity: EditText
    private lateinit var spnSupplier: Spinner
    private lateinit var txtUnitCost: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: InvViewModel by viewModels()
    private var currentRecordId: String? = null
    private val suppliers = mutableListOf<String>()
    private var isSaving = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inv_crud)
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
        txtProductCode = findViewById(R.id.txtProductCode)
        txtProductName = findViewById(R.id.txtProductName)
        txtQuantity = findViewById(R.id.txtQuantity)
        spnSupplier = findViewById(R.id.spnSupplier)
        txtUnitCost = findViewById(R.id.txtUnitCost)
        txtDateTime = findViewById(R.id.txtDateTime)

        currentRecordId = intent.getStringExtra(EXTRA_ID)

        lifecycleScope.launch {
            loadSuppliers()
            val recordId = currentRecordId
            if (!recordId.isNullOrEmpty()) {
                loadExistingData(recordId)
            } else {
                txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
            }
        }
    }

    private suspend fun loadSuppliers() {
        suppliers.clear()
        suppliers.addAll(viewModel.fetchCatalog())
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, suppliers)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnSupplier.adapter = adapter
        if (suppliers.isEmpty()) showMessage(R.string.inv_error_no_supplier)
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId)
        if (item == null) {
            showMessage(R.string.TextDataNoFound)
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
        txtProductCode.setText(item.productCode)
        txtProductName.setText(item.productName)
        txtQuantity.setText(item.quantity.toString())
        val pos = suppliers.indexOf(item.supplier)
        if (pos >= 0) spnSupplier.setSelection(pos)
        txtUnitCost.setText(item.unitCost.toString())
        txtDateTime.setText(item.entryDateTime)
    }

    private fun doSave() {
        if (isSaving) return

        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim().toIntOrNull() ?: 0
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val productCode = txtProductCode.text.toString().trim()
        val productName = txtProductName.text.toString().trim()
        val quantity = txtQuantity.text.toString().trim().toIntOrNull() ?: 0
        val supplier = spnSupplier.selectedItem?.toString().orEmpty()
        val unitCost = txtUnitCost.text.toString().trim().toDoubleOrNull() ?: 0.0
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || email.isEmpty() ||
            productCode.isEmpty() || productName.isEmpty()
        ) {
            showMessage(R.string.inv_error_required_fields)
            return
        }
        if (!id.matches(Regex("^\\d{9,12}$"))) {
            showMessage(R.string.inv_error_invalid_id)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage(R.string.inv_error_invalid_email)
            return
        }
        if (supplier.isEmpty()) {
            showMessage(R.string.inv_error_no_supplier)
            return
        }
        if (quantity <= 0) {
            showMessage(R.string.inv_error_quantity)
            return
        }
        if (unitCost <= 0.0) {
            showMessage(R.string.inv_error_unit_cost)
            return
        }
        val entryDateTime = util.parseStringToDateTimeModern(dateTimeStr)
        if (entryDateTime == null) {
            showMessage(R.string.inv_error_date_format)
            return
        }
        if (entryDateTime.isAfter(LocalDateTime.now())) {
            showMessage(R.string.inv_error_date_future)
            return
        }

        val model = InvModel(
            recordId = currentRecordId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            productCode = productCode,
            productName = productName,
            quantity = quantity,
            supplier = supplier,
            unitCost = unitCost,
            entryDateTime = util.formatDateTime(entryDateTime)
        )

        isSaving = true
        lifecycleScope.launch {
            try {
                if (viewModel.isProductCodeTaken(productCode, currentRecordId)) {
                    showMessage(R.string.TextDuplicateData)
                    return@launch
                }
                val success = viewModel.save(model, currentRecordId.isNullOrEmpty())
                if (success) {
                    showMessage(R.string.TextSaveSuccess)
                    finish()
                } else {
                    showMessage(R.string.TextSaveError)
                }
            } finally {
                isSaving = false
            }
        }
    }

    private fun doDelete() {
        val recordId = currentRecordId
        if (recordId.isNullOrEmpty()) return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(recordId)
                if (success) {
                    showMessage(R.string.TextDeleteSuccess)
                    finish()
                } else {
                    showMessage(R.string.TextDeleteError)
                }
            }
        }
    }

    private fun showMessage(@StringRes message: Int) {
        Toast.makeText(this, getString(message), Toast.LENGTH_SHORT).show()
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