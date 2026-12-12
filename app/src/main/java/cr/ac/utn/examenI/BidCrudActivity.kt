package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.domain.model.BidAmountResult
import cr.ac.utn.examenI.domain.model.BidArticle
import cr.ac.utn.examenI.domain.model.BidModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.BidViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Locale

class BidCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnArticleCode: Spinner
    private lateinit var lblMinIncrement: TextView
    private lateinit var txtDescription: EditText
    private lateinit var txtBidAmount: EditText
    private lateinit var chkAwarded: CheckBox
    private lateinit var txtDateTime: EditText

    private val viewModel: BidViewModel by viewModels()
    private var currentId: String? = null
    private var currentRecordId: String = ""
    private var articles = emptyList<BidArticle>()
    private var isSaving = false

    private val isEditing: Boolean get() = !currentId.isNullOrEmpty()
    private val selectedArticle: BidArticle? get() = articles.getOrNull(spnArticleCode.selectedItemPosition)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bid_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        currentId = intent.getStringExtra(EXTRA_ID)

        spnArticleCode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                showMinimumIncrement()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                lblMinIncrement.text = null
            }
        }

        if (!isEditing) txtDateTime.setText(util.formatDateTime(LocalDateTime.now()))

        lifecycleScope.launch {
            articles = viewModel.loadArticles()
            val labels = articles.map { getString(R.string.bid_article_label, it.code, it.name) }
            spnArticleCode.adapter = ArrayAdapter(
                this@BidCrudActivity,
                android.R.layout.simple_spinner_item,
                labels
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            if (isEditing) loadExistingData(currentId!!)
        }
    }

    private fun bindViews() {
        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)
        spnArticleCode = findViewById(R.id.spnArticleCode)
        lblMinIncrement = findViewById(R.id.lblMinIncrement)
        txtDescription = findViewById(R.id.txtDescription)
        txtBidAmount = findViewById(R.id.txtBidAmount)
        chkAwarded = findViewById(R.id.chkAwarded)
        txtDateTime = findViewById(R.id.txtDateTime)
    }

    private fun showMinimumIncrement() {
        val article = selectedArticle ?: return
        lifecycleScope.launch {
            val increment = viewModel.getMinimumIncrement(article.code)
            lblMinIncrement.text = getString(R.string.bid_min_increment, formatAmount(increment))
        }
    }

    private suspend fun loadExistingData(id: String) {
        val item = viewModel.getById(id)
        if (item == null) {
            Toast.makeText(this, R.string.TextDataNoFound, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentRecordId = item.recordId
        txtId.setText(item.id)
        txtId.isEnabled = false
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else null)
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        val position = articles.indexOfFirst { it.code == item.articleCode }
        if (position >= 0) spnArticleCode.setSelection(position)
        txtDescription.setText(item.description)
        txtBidAmount.setText(formatAmount(item.bidAmount))
        chkAwarded.isChecked = item.awarded
        val parsed = util.parseStringToDateTimeModern(item.bidDateTime)
        txtDateTime.setText(if (parsed != null) util.formatDateTime(parsed) else item.bidDateTime)
    }

    private fun buildValidModel(): BidModel? {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val article = selectedArticle
        val amount = txtBidAmount.text.toString().trim().toDoubleOrNull() ?: 0.0
        val dateTimeText = txtDateTime.text.toString().trim()

        val phoneLength = resources.getInteger(R.integer.bid_phone_length)
        val invalidPhone = phoneText.isNotEmpty() &&
                (phoneText.length != phoneLength || !phoneText.all { it.isDigit() })
        val invalidEmail = email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()

        val required = getString(R.string.bid_error_required)
        val checks = listOf(
            Triple(txtId, id.isEmpty(), required),
            Triple(txtName, name.isEmpty(), required),
            Triple(txtFirstName, firstName.isEmpty(), required),
            Triple(txtLastName, lastName.isEmpty(), required),
            Triple(txtPhone, invalidPhone, getString(R.string.bid_error_phone, phoneLength)),
            Triple(txtEmail, invalidEmail, getString(R.string.bid_error_email)),
            Triple(txtBidAmount, amount <= 0.0, getString(R.string.bid_error_amount))
        )
        checks.firstOrNull { it.second }?.let { (field, _, message) ->
            field.error = message
            field.requestFocus()
            return null
        }

        if (article == null) {
            Toast.makeText(this, R.string.bid_error_article, Toast.LENGTH_SHORT).show()
            return null
        }

        val dateTime = util.parseStringToDateTimeModern(dateTimeText)
        if (dateTime == null) {
            txtDateTime.error = getString(R.string.bid_error_date_format)
            txtDateTime.requestFocus()
            return null
        }
        if (dateTime.isAfter(LocalDateTime.now())) {
            txtDateTime.error = getString(R.string.bid_error_date_future)
            txtDateTime.requestFocus()
            return null
        }

        return BidModel(
            recordId = currentRecordId,
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phoneText.toIntOrNull() ?: 0,
            email = email,
            address = address,
            articleCode = article.code,
            description = txtDescription.text.toString().trim(),
            bidAmount = amount,
            awarded = chkAwarded.isChecked,
            bidDateTime = util.formatDateTime(dateTime)
        )
    }

    private fun doSave() {
        if (isSaving) return
        val model = buildValidModel() ?: return
        isSaving = true

        lifecycleScope.launch {
            try {
                if (viewModel.isDuplicate(model.id, model.articleCode, model.bidAmount, currentId)) {
                    txtBidAmount.error = getString(R.string.TextDuplicateData)
                    txtBidAmount.requestFocus()
                    return@launch
                }

                when (val result = viewModel.validateBidAmount(model.articleCode, model.bidAmount, currentId)) {
                    is BidAmountResult.NotHigherThanPrevious -> {
                        txtBidAmount.error = getString(R.string.bid_error_not_higher, formatAmount(result.previousMax))
                        txtBidAmount.requestFocus()
                        return@launch
                    }
                    is BidAmountResult.BelowMinimumIncrement -> {
                        txtBidAmount.error = getString(R.string.bid_error_min_increment, formatAmount(result.minimumRequired))
                        txtBidAmount.requestFocus()
                        return@launch
                    }
                    BidAmountResult.Valid -> Unit
                }

                if (viewModel.save(model, !isEditing)) {
                    Toast.makeText(this@BidCrudActivity, R.string.TextSaveSuccess, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@BidCrudActivity, R.string.TextSaveError, Toast.LENGTH_SHORT).show()
                }
            } finally {
                isSaving = false
            }
        }
    }

    private fun doDelete() {
        val recordKey = currentId ?: return
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                if (viewModel.delete(recordKey)) {
                    Toast.makeText(this@BidCrudActivity, R.string.TextDeleteSuccess, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@BidCrudActivity, R.string.TextDeleteError, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun formatAmount(value: Double): String =
        String.format(Locale.US, getString(R.string.bid_amount_format), value)

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.mnu_delete)?.isVisible = isEditing
        return super.onPrepareOptionsMenu(menu)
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
