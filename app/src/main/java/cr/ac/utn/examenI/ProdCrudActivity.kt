package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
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
import cr.ac.utn.examenI.domain.model.ProdModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ProdViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ProdCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtOrderNum: EditText
    private lateinit var chkProdA: CheckBox
    private lateinit var chkProdB: CheckBox
    private lateinit var chkProdC: CheckBox
    private lateinit var txtQuantity: EditText
    private lateinit var spnTargetCompany: Spinner
    private lateinit var txtStartDate: EditText

    private val viewModel: ProdViewModel by viewModels()
    private var currentId: String? = null
    private val categories = mutableListOf("Intel", "Amazon", "Walmart", "Dos Pinos")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_prod_crud)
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
        txtOrderNum = findViewById(R.id.txtOrderNum)
        chkProdA = findViewById(R.id.chkProdA)
        chkProdB = findViewById(R.id.chkProdB)
        chkProdC = findViewById(R.id.chkProdC)
        txtQuantity = findViewById(R.id.txtQuantity)
        spnTargetCompany = findViewById(R.id.spnTargetCompany)
        txtStartDate = findViewById(R.id.txtStartDate)

        updateSpinner()

        lifecycleScope.launch {
            val fetched = viewModel.fetchCatalog()
            if (fetched.isNotEmpty()) {
                categories.clear()
                categories.addAll(fetched)
                updateSpinner()
            }
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtStartDate.setText(util.formatDateTime(LocalDateTime.now()))
        }


    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnTargetCompany.adapter = adapter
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
            txtOrderNum.setText(item.orderNumber)
            chkProdA.isChecked = item.productName.contains("Producto A")
            chkProdB.isChecked = item.productName.contains("Producto B")
            chkProdC.isChecked = item.productName.contains("Producto C")
            txtQuantity.setText(item.quantity.toString())
            val pos = categories.indexOf(item.category)
            if (pos >= 0) spnTargetCompany.setSelection(pos)
            txtStartDate.setText(item.orderDate)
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
        val orderNum = txtOrderNum.text.toString().trim()
        val qty = txtQuantity.text.toString().toIntOrNull() ?: 0
        val category = spnTargetCompany.selectedItem?.toString() ?: ""
        val startDate = txtStartDate.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || orderNum.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedProds = mutableListOf<String>()
        if (chkProdA.isChecked) selectedProds.add("Producto A")
        if (chkProdB.isChecked) selectedProds.add("Producto B")
        if (chkProdC.isChecked) selectedProds.add("Producto C")

        val model = ProdModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            orderNumber = orderNum,
            productName = if (selectedProds.isNotEmpty()) selectedProds.joinToString(", ") else "Producto General",
            category = category,
            quantity = qty,
            totalAmount = qty * 100.0,
            status = "PENDIENTE",
            orderDate = startDate
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@ProdCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@ProdCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@ProdCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ProdCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
