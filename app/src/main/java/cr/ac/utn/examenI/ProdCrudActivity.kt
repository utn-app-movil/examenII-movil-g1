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
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import cr.ac.utn.examenI.domain.model.ProdModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ProdViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Calendar
import java.util.Locale

class ProdCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtOrderNum: EditText
    private lateinit var chkProdA: CheckBox
    private lateinit var chkProdB: CheckBox
    private lateinit var chkProdC: CheckBox
    private lateinit var txtQuantity: EditText
    private lateinit var spnTargetCompany: Spinner
    private lateinit var txtStartDate: EditText
    private lateinit var txtDeliveryDate: EditText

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
        txtOrderNum = findViewById(R.id.txtOrderNum)
        chkProdA = findViewById(R.id.chkProdA)
        chkProdB = findViewById(R.id.chkProdB)
        chkProdC = findViewById(R.id.chkProdC)
        txtQuantity = findViewById(R.id.txtQuantity)
        spnTargetCompany = findViewById(R.id.spnTargetCompany)
        txtStartDate = findViewById(R.id.txtStartDate)
        txtDeliveryDate = findViewById(R.id.txtDeliveryDate)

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
        }

        txtStartDate.isFocusable = false
        txtStartDate.setOnClickListener { showDateTimePicker(txtStartDate) }

        txtDeliveryDate.isFocusable = false
        txtDeliveryDate.setOnClickListener { showDateTimePicker(txtDeliveryDate) }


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
            txtOrderNum.setText(item.orderNumber)
            chkProdA.isChecked = item.productName.contains("Producto A")
            chkProdB.isChecked = item.productName.contains("Producto B")
            chkProdC.isChecked = item.productName.contains("Producto C")
            txtQuantity.setText(item.quantity.toString())
            val pos = categories.indexOf(item.category)
            if (pos >= 0) spnTargetCompany.setSelection(pos)
            txtStartDate.setText(item.orderDate)
            txtDeliveryDate.setText(item.deliveryDate)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val orderNum = txtOrderNum.text.toString().trim()
        val qty = txtQuantity.text.toString().toIntOrNull() ?: 0
        val category = spnTargetCompany.selectedItem?.toString() ?: ""
        val startDate = txtStartDate.text.toString().trim()
        val deliveryDate = txtDeliveryDate.text.toString().trim()

        if (id.isEmpty()) {
            Toast.makeText(this, "La cédula del cliente es obligatoria.", Toast.LENGTH_SHORT).show()
            return
        }

        if (orderNum.isEmpty()) {
            Toast.makeText(this, "El número de orden es requerido.", Toast.LENGTH_SHORT).show()
            return
        }

        if (qty <= 0) {
            Toast.makeText(this, "La cantidad debe ser mayor a cero.", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (deliveryDate.isNotEmpty() && startDate.isNotEmpty() && deliveryDate <= startDate) {
            Toast.makeText(this, "La fecha de entrega debe ser posterior a la fecha de inicio.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            // Validacion de Numero de orden duplicado
            val allOrders = viewModel.itemsFlow.first()
            val isDuplicate = allOrders.any { it.orderNumber == orderNum && it.id != currentId }
            if (isDuplicate) {
                Toast.makeText(this@ProdCrudActivity, "Error: El número de orden '$orderNum' ya existe.", Toast.LENGTH_LONG).show()
                return@launch
            }

            val selectedProds = mutableListOf<String>()
            if (chkProdA.isChecked) selectedProds.add("Producto A")
            if (chkProdB.isChecked) selectedProds.add("Producto B")
            if (chkProdC.isChecked) selectedProds.add("Producto C")

            val model = ProdModel(
                id = id,
                orderNumber = orderNum,
                productName = if (selectedProds.isNotEmpty()) selectedProds.joinToString(", ") else "Producto General",
                category = category,
                quantity = qty,
                orderDate = startDate,
                deliveryDate = deliveryDate
            )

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

    private fun showDateTimePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val dpd = DatePickerDialog(this, { _, y, m, d ->
            val tpd = TimePickerDialog(this, { _, h, min ->
                val dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d %02d:%02d", y, m + 1, d, h, min)
                editText.setText(dateStr)
            }, hour, minute, true) // true para formato 24h
            tpd.show()
        }, year, month, day)
        dpd.show()
    }
}
