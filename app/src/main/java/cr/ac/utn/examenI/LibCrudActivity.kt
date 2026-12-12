package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.remote.LIB_BOOK_SEPARATOR
import cr.ac.utn.examenI.domain.model.LibModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.LibViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class LibCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var containerBooks: LinearLayout
    private lateinit var spnBranch: Spinner
    private lateinit var txtResDate: EditText
    private lateinit var txtRetDate: EditText

    private val bookCheckBoxes = mutableListOf<CheckBox>()
    private var branches: List<String> = emptyList()
    private var pendingBranch: String? = null

    private val viewModel: LibViewModel by viewModels()
    private var currentId: String? = null
    private var currentRecordId: String? = null
    private var currentCreatedBy: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lib_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lib_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        buildBookCheckBoxes()

        val extraId = intent.getStringExtra(EXTRA_ID)
        currentId = extraId
        if (!extraId.isNullOrEmpty()) {
            loadExistingData(extraId)
        } else {
            txtResDate.setText(util.formatDateTime(LocalDateTime.now()))
            txtRetDate.setText(util.formatDateTime(LocalDateTime.now().plusDays(7)))
        }
    }

    override fun onResume() {
        super.onResume()
        // GET /api/books/catalog -> Room -> populate the branch spinner from Room
        lifecycleScope.launch { bindBranches(viewModel.fetchCatalog()) }
    }

    private fun bindViews() {
        txtId = findViewById(R.id.lib_txtId)
        txtName = findViewById(R.id.lib_txtName)
        txtFirstName = findViewById(R.id.lib_txtFirstName)
        txtLastName = findViewById(R.id.lib_txtLastName)
        txtPhone = findViewById(R.id.lib_txtPhone)
        txtEmail = findViewById(R.id.lib_txtEmail)
        txtAddress = findViewById(R.id.lib_txtAddress)
        containerBooks = findViewById(R.id.lib_containerBooks)
        spnBranch = findViewById(R.id.lib_spnBranch)
        txtResDate = findViewById(R.id.lib_txtResDate)
        txtRetDate = findViewById(R.id.lib_txtRetDate)
    }

    private fun buildBookCheckBoxes() {
        resources.getStringArray(R.array.lib_books).forEach { title ->
            val checkBox = CheckBox(this).apply { text = title }
            bookCheckBoxes.add(checkBox)
            containerBooks.addView(checkBox)
        }
    }

    private fun bindBranches(list: List<String>) {
        val selected = (spnBranch.selectedItem as? String) ?: pendingBranch
        branches = if (!selected.isNullOrEmpty() && selected !in list) list + selected else list
        spnBranch.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, branches)
        selected?.let {
            val index = branches.indexOf(it)
            if (index >= 0) spnBranch.setSelection(index)
        }
    }

    private fun loadExistingData(id: String) {
        lifecycleScope.launch {
            val item = viewModel.getById(id)
            if (item == null) {
                Toast.makeText(this@LibCrudActivity, getString(R.string.TextDataNoFound), Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            currentRecordId = item.recordId.ifEmpty { item.id }
            currentCreatedBy = item.createdBy
            txtId.setText(item.id)
            txtId.isEnabled = false
            txtName.setText(item.name)
            txtFirstName.setText(item.firstName)
            txtLastName.setText(item.lastName)
            txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
            txtEmail.setText(item.email)
            txtAddress.setText(item.address)
            val selectedBooks = item.reservedBooks.split(LIB_BOOK_SEPARATOR)
            bookCheckBoxes.forEach { it.isChecked = it.text.toString() in selectedBooks }
            txtResDate.setText(item.reservationDateTime)
            txtRetDate.setText(item.returnDateTime)
            pendingBranch = item.branch
            bindBranches(branches)
        }
    }

    private fun isFilled(vararg fields: EditText): Boolean {
        var ok = true
        fields.forEach {
            if (it.text.toString().isBlank()) {
                it.error = getString(R.string.lib_error_required)
                ok = false
            }
        }
        return ok
    }

    private fun doSave() {
        if (!isFilled(txtId, txtName, txtFirstName, txtLastName, txtPhone, txtEmail, txtAddress, txtResDate, txtRetDate)) return

        val id = txtId.text.toString().trim()
        if (!id.matches(Regex("\\d{9,12}"))) {
            txtId.error = getString(R.string.lib_error_id)
            return
        }
        val phone = txtPhone.text.toString().trim().toIntOrNull()
        if (phone == null) {
            txtPhone.error = getString(R.string.lib_error_phone)
            return
        }
        val email = txtEmail.text.toString().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            txtEmail.error = getString(R.string.lib_error_email)
            return
        }
        val selectedBooks = bookCheckBoxes.filter { it.isChecked }.map { it.text.toString() }
        if (selectedBooks.isEmpty()) {
            Toast.makeText(this, getString(R.string.lib_error_books), Toast.LENGTH_SHORT).show()
            return
        }
        val branch = spnBranch.selectedItem as? String
        if (branch.isNullOrEmpty()) {
            Toast.makeText(this, getString(R.string.lib_error_branch), Toast.LENGTH_SHORT).show()
            return
        }

        val resDate = util.parseStringToDateTimeModern(txtResDate.text.toString())
        if (resDate == null) {
            txtResDate.error = getString(R.string.lib_error_date_format)
            return
        }
        val retDate = util.parseStringToDateTimeModern(txtRetDate.text.toString())
        if (retDate == null) {
            txtRetDate.error = getString(R.string.lib_error_date_format)
            return
        }
        if (!retDate.isAfter(resDate)) {
            txtRetDate.error = getString(R.string.lib_error_date_order)
            return
        }
        val resText = util.formatDateTime(resDate)
        val retText = util.formatDateTime(retDate)

        lifecycleScope.launch {
            val progress = util.showProgressDialog(this@LibCrudActivity, getString(R.string.lib_saving))
            try {
                val isNew = currentId.isNullOrEmpty()

                // Duplicate = same reader + same branch + same reservation date/time (another record)
                viewModel.syncList()
                val duplicate = viewModel.itemsFlow.first().any {
                    it.recordId != currentRecordId &&
                            it.id == id && it.branch == branch && it.reservationDateTime == resText
                }
                if (duplicate) {
                    Toast.makeText(this@LibCrudActivity, getString(R.string.TextDuplicateData), Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val model = LibModel(
                    recordId = currentRecordId.orEmpty(),
                    id = id,
                    name = txtName.text.toString().trim(),
                    firstName = txtFirstName.text.toString().trim(),
                    lastName = txtLastName.text.toString().trim(),
                    phone = phone,
                    email = email,
                    address = txtAddress.text.toString().trim(),
                    reservedBooks = selectedBooks.joinToString(LIB_BOOK_SEPARATOR),
                    branch = branch,
                    reservationDateTime = resText,
                    returnDateTime = retText,
                    createdBy = currentCreatedBy
                )

                if (viewModel.save(model, isNew)) {
                    Toast.makeText(this@LibCrudActivity, getString(R.string.TextSaveSuccess), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@LibCrudActivity, getString(R.string.TextSaveError), Toast.LENGTH_SHORT).show()
                }
            } finally {
                progress.dismiss()
            }
        }
    }

    private fun doDelete() {
        val recordId = currentRecordId ?: return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val progress = util.showProgressDialog(this@LibCrudActivity, getString(R.string.lib_deleting))
                try {
                    if (viewModel.delete(recordId)) {
                        Toast.makeText(this@LibCrudActivity, getString(R.string.TextDeleteSuccess), Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@LibCrudActivity, getString(R.string.TextDeleteError), Toast.LENGTH_SHORT).show()
                    }
                } finally {
                    progress.dismiss()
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