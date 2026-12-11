package cr.ac.utn.examenI

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.DashModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.DashViewModel
import kotlinx.coroutines.launch

class DashCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtContributionsTotal: EditText
    private lateinit var txtMonth: EditText
    private lateinit var txtYear: EditText

    private val viewModel: DashViewModel by viewModels()
    private var currentId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dash_crud)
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
        txtContributionsTotal = findViewById(R.id.txtContributionsTotal)
        txtMonth = findViewById(R.id.txtMonth)
        txtYear = findViewById(R.id.txtYear)

        lifecycleScope.launch {
            viewModel.fetchCatalog()
        }

        currentId = intent.getStringExtra(EXTRA_ID)
        if (!currentId.isNullOrEmpty()) {
            loadExistingData(currentId!!)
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
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            txtContributionsTotal.setText(item.contributionsTotal.toString())
            txtMonth.setText(item.month.toString())
            txtYear.setText(item.year.toString())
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
        val total = txtContributionsTotal.text.toString().toDoubleOrNull() ?: 0.0
        val monthVal = txtMonth.text.toString().toIntOrNull() ?: 1
        val yearVal = txtYear.text.toString().toIntOrNull() ?: 2025

        if (id.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Por favor complete la información requerida.", Toast.LENGTH_SHORT).show()
            return
        }

        if (monthVal < 1 || monthVal > 12) {
            Toast.makeText(this, "El mes debe estar entre 1 y 12.", Toast.LENGTH_SHORT).show()
            return
        }

        if (total < 0) {
            Toast.makeText(this, "El total de contribuciones no puede ser negativo.", Toast.LENGTH_SHORT).show()
            return
        }

        val model = DashModel(
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            email = email,
            address = address,
            contributionsTotal = total,
            month = monthVal,
            year = yearVal
        )

        lifecycleScope.launch {
            val success = viewModel.save(model, currentId.isNullOrEmpty())
            if (success) {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@DashCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@DashCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@DashCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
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
