package cr.ac.utn.examenI

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import cr.ac.utn.examenI.domain.model.ExchModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ExchViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ExchCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtExchangeRate: EditText
    private lateinit var txtAmountToExchange: EditText
    private lateinit var spnCurrencyType: Spinner
    private lateinit var spnBank: Spinner
    private lateinit var txtTotalAmountToPay: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: ExchViewModel by viewModels()
    private var currentId: String? = null
    private var currentRecordId: String = ""
    private val currencyListCodes = mutableListOf<String>()
    private val bankListNames = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exch_crud)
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
        txtExchangeRate = findViewById(R.id.txtExchangeRate)
        txtAmountToExchange = findViewById(R.id.txtAmountToExchange)
        spnCurrencyType = findViewById(R.id.spnCurrencyType)
        spnBank = findViewById(R.id.spnBank)
        txtTotalAmountToPay = findViewById(R.id.txtTotalAmountToPay)
        txtDateTime = findViewById(R.id.txtDateTime)

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { calculateTotal() }
            override fun afterTextChanged(s: Editable?) {}
        }
        txtExchangeRate.addTextChangedListener(watcher)
        txtAmountToExchange.addTextChangedListener(watcher)

        lifecycleScope.launch {
            viewModel.syncCatalog()
        }

        lifecycleScope.launch {
            viewModel.currenciesFlow.collectLatest { currencies ->
                currencyListCodes.clear()
                currencyListCodes.addAll(currencies.map { it.code })
                val displayList = currencies.map { if (it.name.isNotEmpty()) "${it.code} - ${it.name}" else it.code }
                val adapterCurr = ArrayAdapter(this@ExchCrudActivity, android.R.layout.simple_spinner_item, displayList)
                adapterCurr.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnCurrencyType.adapter = adapterCurr
            }
        }

        lifecycleScope.launch {
            viewModel.banksFlow.collectLatest { banks ->
                bankListNames.clear()
                bankListNames.addAll(banks.map { it.name })
                val adapterBank = ArrayAdapter(this@ExchCrudActivity, android.R.layout.simple_spinner_item, bankListNames)
                adapterBank.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnBank.adapter = adapterBank
            }
        }

        spnCurrencyType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in currencyListCodes.indices) {
                    val code = currencyListCodes[position]
                    lifecycleScope.launch {
                        val rateEntity = viewModel.getRateByCode(code)
                        if (rateEntity != null) {
                            txtExchangeRate.setText(rateEntity.rate.toString())
                        }
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
        }
    }

    private fun calculateTotal() {
        val rate = txtExchangeRate.text.toString().toDoubleOrNull() ?: 0.0
        val amount = txtAmountToExchange.text.toString().toDoubleOrNull() ?: 0.0
        val total = rate * amount
        txtTotalAmountToPay.setText(String.format("%.2f", total))
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            currentRecordId = item.recordId
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phoneStr.isNotEmpty()) item.phoneStr else if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtExchangeRate.setText(item.exchangeRate.toString())
            txtAmountToExchange.setText(item.amountToExchange.toString())
            selectSpinnerByCode(spnCurrencyType, currencyListCodes, item.currencyType)
            selectSpinnerByName(spnBank, bankListNames, item.bank)
            txtTotalAmountToPay.setText(item.totalAmountToPay.toString())
            txtDateTime.setText(item.exchangeDateTime)
        }
    }

    private fun selectSpinnerByCode(spinner: Spinner, list: List<String>, code: String) {
        val index = list.indexOf(code)
        if (index >= 0) spinner.setSelection(index)
    }

    private fun selectSpinnerByName(spinner: Spinner, list: List<String>, name: String) {
        val index = list.indexOf(name)
        if (index >= 0) spinner.setSelection(index)
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneStr = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val rate = txtExchangeRate.text.toString().toDoubleOrNull() ?: 0.0
        val amount = txtAmountToExchange.text.toString().toDoubleOrNull() ?: 0.0
        val selectedCurrIndex = spnCurrencyType.selectedItemPosition
        val currencyType = if (selectedCurrIndex in currencyListCodes.indices) currencyListCodes[selectedCurrIndex] else ""
        val bank = spnBank.selectedItem?.toString() ?: ""
        val total = rate * amount
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese Cédula y Nombre.", Toast.LENGTH_SHORT).show()
            return
        }

        if (rate <= 0.0 || amount <= 0.0) {
            Toast.makeText(this, "El tipo de cambio y el monto deben ser mayores a 0.", Toast.LENGTH_SHORT).show()
            return
        }

        val parsedDate = util.parseStringToDateTimeModern(dateTimeStr)
        if (parsedDate != null && parsedDate.isAfter(LocalDateTime.now())) {
            Toast.makeText(this, "La fecha y hora no puede ser mayor a la actual.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val createdBy = viewModel.getCurrentUserId()
            if (createdBy.isNullOrEmpty()) {
                Toast.makeText(this@ExchCrudActivity, "No se puede guardar: no hay sesión activa.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val model = ExchModel(
                recordId = currentRecordId,
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phoneStr = phoneStr,
                email = email,
                address = address,
                exchangeRate = rate,
                amountToExchange = amount,
                currencyType = currencyType,
                bank = bank,
                totalAmountToPay = total,
                exchangeDateTime = dateTimeStr,
                createdBy = createdBy
            )

            val (success, errorMsg) = viewModel.saveWithDetails(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@ExchCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@ExchCrudActivity, "Error al guardar: $errorMsg", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun doDelete() {
        val idToDelete = if (currentRecordId.isNotEmpty()) currentRecordId else txtId.text.toString().trim()
        val altId = txtId.text.toString().trim()
        if (idToDelete.isEmpty()) {
            Toast.makeText(this, "No hay registro seleccionado para eliminar.", Toast.LENGTH_SHORT).show()
            return
        }
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val (success, errorMsg) = viewModel.deleteWithDetails(idToDelete, altId)
                if (success) {
                    Toast.makeText(this@ExchCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ExchCrudActivity, "Error al eliminar: $errorMsg", Toast.LENGTH_LONG).show()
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
