
package cr.ac.utn.examenI

import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.repository.VacApiException
import cr.ac.utn.examenI.domain.model.VacModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.VacViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate

class VacCrudActivity : AppCompatActivity() {

    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtAppliedDoses: EditText
    private lateinit var txtNextDoseDate: EditText
    private lateinit var spnVaccineType: Spinner

    private val viewModel: VacViewModel by viewModels()

    private var currentId: String? = null
    private var existing: VacModel? = null
    private var vaccineDoses = emptyMap<String, Int>()
    private var boosterMonths = emptyMap<String, Int>()
    private var lastVaccine: String? = null

    private var ready = false
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_vac_crud)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                bars.left, bars.top, bars.right, bars.bottom
            )
            insets
        }

        txtId = findViewById(R.id.txtId)
        txtName = findViewById(R.id.txtName)
        txtFirstName = findViewById(R.id.txtFirstName)
        txtLastName = findViewById(R.id.txtLastName)
        txtPhone = findViewById(R.id.txtPhone)
        txtEmail = findViewById(R.id.txtEmail)
        txtAddress = findViewById(R.id.txtAddress)

        spnVaccineType = findViewById(R.id.spnVaccineType)
        txtAppliedDoses = findViewById(R.id.txtLocation)
        txtNextDoseDate = findViewById(R.id.txtDateTime)

        txtAppliedDoses.inputType = InputType.TYPE_CLASS_NUMBER
        txtAppliedDoses.hint = "Dosis aplicadas"
        txtNextDoseDate.hint = "yyyy-MM-dd"

        setLabel(txtAppliedDoses, "Dosis aplicadas")
        setLabel(txtNextDoseDate, "Próximo refuerzo")

        currentId = intent.getStringExtra(EXTRA_ID)

        loadData()
    }

    private fun setLabel(field: EditText, label: String) {
        val parent = field.parent as? LinearLayout ?: return
        val index = parent.indexOfChild(field)

        if (index > 0) {
            (parent.getChildAt(index - 1) as? TextView)
                ?.text = label
        }
    }

    private fun loadData() {
        runRequest(R.string.TextDataNoFound) {
            viewModel.fetchCatalog()

            vaccineDoses = viewModel.getVaccineCatalog()
                .mapNotNull { item ->
                    item.numericValue?.toInt()?.let {
                        item.description to it
                    }
                }.toMap()

            boosterMonths = viewModel.getBoosterCatalog()
                .mapNotNull { item ->
                    item.numericValue?.toInt()?.let {
                        item.description to it
                    }
                }.toMap()

            check(vaccineDoses.isNotEmpty())

            val vaccines = vaccineDoses.keys.sorted()

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                vaccines
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spnVaccineType.adapter = adapter

            currentId?.let { id ->
                existing = checkNotNull(viewModel.getById(id))
                existing?.let { loadExistingData(it, vaccines) }
            }

            lastVaccine = selectedVaccine()
            updateCatalogFields(existing == null)

            spnVaccineType.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {

                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val vaccine = selectedVaccine()
                        val changed = vaccine != lastVaccine

                        lastVaccine = vaccine
                        updateCatalogFields(changed)
                    }

                    override fun onNothingSelected(
                        parent: AdapterView<*>?
                    ) {}
                }

            ready = true
        }
    }

    private fun selectedVaccine(): String =
        spnVaccineType.selectedItem?.toString().orEmpty()

    private fun updateCatalogFields(suggestDate: Boolean) {
        val vaccine = selectedVaccine()
        val total = vaccineDoses[vaccine] ?: return

        setLabel(txtAppliedDoses, "Dosis aplicadas (máx. $total)")

        val months = boosterMonths[vaccine]

        if (suggestDate && months != null && months > 0) {
            txtNextDoseDate.setText(
                LocalDate.now()
                    .plusMonths(months.toLong())
                    .toString()
            )
        }
    }

    private fun loadExistingData(
        item: VacModel,
        vaccines: List<String>
    ) {
        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(item.phone.toString())
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtAppliedDoses.setText(item.doseNumber.toString())
        txtNextDoseDate.setText(item.nextDoseDate)

        val position = vaccines.indexOf(item.vaccineName)

        check(position >= 0)
        spnVaccineType.setSelection(position)
    }

    private fun doSave() {
        if (!ready || busy) return

        val fields = listOf(
            txtId, txtName, txtFirstName, txtLastName,
            txtPhone, txtEmail, txtAddress, txtAppliedDoses
        )

        fields.firstOrNull { it.text.isBlank() }?.let {
            it.error = "Campo requerido"
            it.requestFocus()
            return
        }

        val id = txtId.text.toString().trim()
        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val vaccine = selectedVaccine()

        if (!id.matches(Regex("[0-9]{9,12}"))) {
            txtId.error = "Identificación inválida"
            return
        }

        val phoneNumber = phone.toIntOrNull()

        if (phoneNumber == null || phoneNumber <= 0) {
            txtPhone.error = "Teléfono inválido"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            txtEmail.error = "Correo inválido"
            return
        }

        val total = vaccineDoses[vaccine] ?: return
        val doses = txtAppliedDoses.text.toString().toIntOrNull()

        if (doses == null || doses !in 1..total) {
            txtAppliedDoses.error = "Ingrese entre 1 y $total dosis"
            return
        }

        var nextDate = ""

        if (doses < total) {
            nextDate = txtNextDoseDate.text.toString().trim()

            val date = runCatching {
                LocalDate.parse(nextDate)
            }.getOrNull()

            if (date == null) {
                txtNextDoseDate.error = "Fecha inválida"
                return
            }

            val changed = nextDate != existing?.nextDoseDate

            if (changed && !date.isAfter(LocalDate.now())) {
                txtNextDoseDate.error =
                    "La fecha debe ser posterior a hoy"
                return
            }
        }

        val model = VacModel(
            recordId = existing?.recordId.orEmpty(),
            id = id,
            name = txtName.text.toString().trim(),
            firstName = txtFirstName.text.toString().trim(),
            lastName = txtLastName.text.toString().trim(),
            phone = phoneNumber,
            email = email,
            address = txtAddress.text.toString().trim(),
            vaccineName = vaccine,
            doseNumber = doses,
            nextDoseDate = nextDate
        )

        runRequest(R.string.TextSaveError) {
            if (viewModel.save(model, existing == null)) {
                showMessage(getString(R.string.TextSaveSuccess))
                finish()
            } else {
                showMessage(getString(R.string.TextSaveError))
            }
        }
    }

    private fun doDelete() {
        if (!ready || busy) return

        val recordId = currentId ?: return

        util.showDialogCondition(
            this,
            getString(R.string.TextDeleteQuestion)
        ) {
            runRequest(R.string.TextDeleteError) {
                if (viewModel.delete(recordId)) {
                    showMessage(
                        getString(R.string.TextDeleteSuccess)
                    )
                    finish()
                } else {
                    showMessage(
                        getString(R.string.TextDeleteError)
                    )
                }
            }
        }
    }

    private fun runRequest(
        errorResource: Int,
        action: suspend () -> Unit
    ) {
        if (busy) return
        busy = true

        lifecycleScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: VacApiException) {
                showMessage(
                    e.message ?: getString(errorResource)
                )
            } catch (e: Exception) {
                showMessage(getString(errorResource))
            } finally {
                busy = false
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this, message, Toast.LENGTH_LONG
        ).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)

        menu?.findItem(R.id.mnu_delete)?.isVisible =
            !currentId.isNullOrEmpty()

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
