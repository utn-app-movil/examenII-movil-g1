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
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.domain.model.MarkModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.MarkViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class MarkCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtCode: EditText
    private lateinit var txtCampaignName: EditText
    private lateinit var txtBudget: EditText
    private lateinit var spnChannel: Spinner
    private lateinit var txtLeader: EditText
    private lateinit var spnProvince: Spinner
    private lateinit var txtStartDate: EditText
    private lateinit var txtEndDate: EditText

    private val viewModel: MarkViewModel by viewModels()
    private var currentId: String? = null
    private var currentItem: MarkModel? = null
    private val channels = mutableListOf<String>()
    private val provinces = mutableListOf<String>()
    private val budgetLimits = mutableMapOf<String, Double>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mark_crud)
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
        txtCode = findViewById(R.id.txtCode)
        txtCampaignName = findViewById(R.id.txtCampaignName)
        txtBudget = findViewById(R.id.txtBudget)
        spnChannel = findViewById(R.id.spnChannel)
        txtLeader = findViewById(R.id.txtLeader)
        spnProvince = findViewById(R.id.spnProvince)
        txtStartDate = findViewById(R.id.txtStartDate)
        txtEndDate = findViewById(R.id.txtEndDate)

        currentId = intent.getStringExtra(EXTRA_ID)

        // Error 10 fix: load catalogs first, then the record, in a single coroutine
        lifecycleScope.launch {
            loadCatalogs()
            if (!currentId.isNullOrEmpty()) {
                loadExistingData(currentId!!)
            } else {
                txtStartDate.setText(util.formatDate(LocalDate.now()))
                txtEndDate.setText(util.formatDate(LocalDate.now().plusMonths(6)))
            }
        }
    }

    private suspend fun loadCatalogs() {
        val db = AppDatabase.getInstance(applicationContext)

        channels.clear()
        channels.addAll(viewModel.fetchCatalog())
        budgetLimits.clear()
        db.markCatalogDao().getBudgetLimits().forEach { budgetLimits[it.channel] = it.maxBudget }
        spnChannel.adapter = createAdapter(channels)

        provinces.clear()
        provinces.addAll(db.territoryDao().getAllProvinces().map { it.name })
        spnProvince.adapter = createAdapter(provinces)
    }

    private fun createAdapter(items: List<String>): ArrayAdapter<String> {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return adapter
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId) ?: return
        currentItem = item
        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString() else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtCode.setText(item.code)
        txtCode.isEnabled = false
        txtCampaignName.setText(item.campaignName)
        txtBudget.setText(item.budget.toString())
        txtLeader.setText(item.leader)
        txtStartDate.setText(item.startDate)
        txtEndDate.setText(item.endDate)
        val channelPos = channels.indexOf(item.channel)
        if (channelPos >= 0) spnChannel.setSelection(channelPos)
        val provincePos = provinces.indexOf(item.province)
        if (provincePos >= 0) spnProvince.setSelection(provincePos)
    }

    private fun showMessage(resId: Int) {
        Toast.makeText(this, getString(resId), Toast.LENGTH_SHORT).show()
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val code = txtCode.text.toString().trim()
        val campaign = txtCampaignName.text.toString().trim()
        val budgetText = txtBudget.text.toString().trim()
        val budget = budgetText.toDoubleOrNull()
        val channel = spnChannel.selectedItem?.toString() ?: ""
        val province = spnProvince.selectedItem?.toString() ?: ""
        val leader = txtLeader.text.toString().trim()
        val startStr = txtStartDate.text.toString().trim()
        val endStr = txtEndDate.text.toString().trim()

        // Error 9 fix: validations
        if (id.isEmpty() || code.isEmpty() || campaign.isEmpty() || budgetText.isEmpty() ||
            leader.isEmpty() || startStr.isEmpty() || endStr.isEmpty()) {
            showMessage(R.string.mark_msg_required_fields); return
        }
        if (!id.matches(Regex("\\d{9,12}"))) {
            showMessage(R.string.mark_msg_invalid_id); return
        }
        if (budget == null || budget <= 0) {
            showMessage(R.string.mark_msg_budget_invalid); return
        }
        if (channel !in channels) {
            showMessage(R.string.mark_msg_channel_invalid); return
        }
        val maxBudget = budgetLimits[channel]
        if (maxBudget != null && budget > maxBudget) {
            Toast.makeText(this, getString(R.string.mark_msg_budget_limit, maxBudget), Toast.LENGTH_SHORT).show()
            return
        }
        if (province.isEmpty()) {
            showMessage(R.string.mark_msg_province_required); return
        }
        val startDate = util.parseStringToDateModern(startStr)
        val endDate = util.parseStringToDateModern(endStr)
        if (startDate == null || endDate == null) {
            showMessage(R.string.mark_msg_date_format); return
        }
        if (startDate.isAfter(endDate)) {
            showMessage(R.string.mark_msg_date_range); return
        }

        val model = MarkModel(
            recordId = currentId ?: "",
            id = id,
            name = txtName.text.toString().trim(),
            firstName = txtFirstName.text.toString().trim(),
            lastName = txtLastName.text.toString().trim(),
            phone = txtPhone.text.toString().toIntOrNull() ?: 0,
            email = txtEmail.text.toString().trim(),
            address = txtAddress.text.toString().trim(),
            code = code,
            campaignName = campaign,
            budget = budget,
            actualExpense = currentItem?.actualExpense ?: 0.0,
            active = currentItem?.active ?: true,
            channel = channel,
            leader = leader,
            province = province,
            startDate = startStr,
            endDate = endStr
        )

        lifecycleScope.launch {
            // Duplicate validation against the list that comes from the API
            viewModel.syncList()
            val existing = viewModel.itemsFlow.first()
            val duplicated = existing.any {
                it.recordId != currentId &&
                        (it.code.equals(code, ignoreCase = true) || it.campaignName.equals(campaign, ignoreCase = true))
            }
            if (duplicated) {
                showMessage(R.string.mark_msg_duplicate); return@launch
            }

            // Error 8 fix: createdBy with the logged user
            val userId = AppDatabase.getInstance(applicationContext).userSessionDao().getSession()?.userId ?: ""
            val success = viewModel.save(model.copy(createdBy = userId), currentId.isNullOrEmpty())
            if (success) {
                showMessage(R.string.TextSaveSuccess)
                finish()
            } else {
                showMessage(R.string.TextSaveError)
            }
        }
    }

    private fun doDelete() {
        val id = currentId
        if (id.isNullOrEmpty()) {
            showMessage(R.string.mark_msg_nothing_to_delete); return
        }
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val success = viewModel.delete(id)
                if (success) {
                    showMessage(R.string.TextDeleteSuccess)
                    finish()
                } else {
                    showMessage(R.string.TextDeleteError)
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