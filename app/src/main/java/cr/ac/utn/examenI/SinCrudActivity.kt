package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.domain.model.SinModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.SinViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class SinCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtOriginPhone: EditText
    private lateinit var txtRecipientPhone: EditText
    private lateinit var txtRecipientName: EditText
    private lateinit var txtAmount: EditText
    private lateinit var txtDescription: EditText
    private lateinit var txtDateTime: EditText

    private val viewModel: SinViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sin_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtOriginPhone = findViewById(R.id.txtOriginPhone)
        txtRecipientPhone = findViewById(R.id.txtRecipientPhone)
        txtRecipientName = findViewById(R.id.txtRecipientName)
        txtAmount = findViewById(R.id.txtAmount)
        txtDescription = findViewById(R.id.txtDescription)
        txtDateTime = findViewById(R.id.txtDateTime)

        lifecycleScope.launch {
            viewModel.fetchCatalog()
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
        } else {
            txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))
        }
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id) ?: return@launch
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtOriginPhone.setText(item.originPhone)
            txtRecipientPhone.setText(item.recipientPhone)
            txtRecipientName.setText(item.recipientName)
            txtAmount.setText(item.amount.toString())
            txtDescription.setText(item.description)
            txtDateTime.setText(item.dateTime)
        }
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val originPhoneStr = txtOriginPhone.text.toString().trim()
        val recipientPhoneStr = txtRecipientPhone.text.toString().trim()
        val recipientName = txtRecipientName.text.toString().trim()
        val amountVal = txtAmount.text.toString().toDoubleOrNull() ?: 0.0
        val desc = txtDescription.text.toString().trim()
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || recipientPhoneStr.isEmpty() || recipientName.isEmpty() || amountVal <= 0.0) {
            Toast.makeText(this, "Por favor complete todos los campos requeridos.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validation: Destination phone must have 8 digits
        if (recipientPhoneStr.length != 8) {
            Toast.makeText(this, "El número de teléfono destino debe tener exactamente 8 dígitos.", Toast.LENGTH_SHORT).show()
            return
        }

        val originPhoneInt = originPhoneStr.toIntOrNull() ?: 0
        val recipientPhoneInt = recipientPhoneStr.toIntOrNull() ?: 0

        // Validation: Origin and destination phones cannot be equal
        if (originPhoneInt > 0 && recipientPhoneInt > 0 && originPhoneInt == recipientPhoneInt) {
            Toast.makeText(this, "El teléfono origen y destino no pueden ser iguales.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validation: Transaction date/time cannot be greater than current date/time
        val parsedDateTime = util.parseStringToDateTimeModern(dateTimeStr)
        if (parsedDateTime == null || parsedDateTime.isAfter(LocalDateTime.now())) {
            Toast.makeText(this, "La fecha y hora no pueden ser mayores a la actual.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val session = AppDatabase.getInstance(applicationContext).userSessionDao().getSession()
            val createdBy = session?.userId ?: "USR-001"

            val model = SinModel(
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = originPhoneInt,
                originPhone = originPhoneStr,
                recipientPhone = recipientPhoneStr,
                recipientName = recipientName,
                amount = amountVal,
                description = desc,
                dateTime = dateTimeStr,
                createdBy = createdBy
            )

            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@SinCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@SinCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@SinCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@SinCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
