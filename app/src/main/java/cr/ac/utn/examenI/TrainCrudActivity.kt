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
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.examenI.data.local.CourseEntity
import cr.ac.utn.examenI.domain.model.TrainModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.TrainViewModel
import kotlinx.coroutines.launch

class TrainCrudActivity : AppCompatActivity() {
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var spnCourseName: Spinner
    private lateinit var txtInstructor: EditText
    private lateinit var txtHours: EditText
    private lateinit var txtGrade: EditText
    private lateinit var chkApproved: CheckBox

    private val viewModel: TrainViewModel by viewModels {
        TrainViewModel.Factory(application) }
    private var currentId: String? = null
    private var courses = emptyList<CourseEntity>()
    private var minGrade = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_train_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtId = findViewById(R.id.train_txtId)
        txtName = findViewById(R.id.train_txtName)
        txtFirstName = findViewById(R.id.train_txtFirstName)
        txtLastName = findViewById(R.id.train_txtLastName)
        txtPhone = findViewById(R.id.train_txtPhone)
        txtEmail = findViewById(R.id.train_txtEmail)
        txtAddress = findViewById(R.id.train_txtAddress)
        spnCourseName = findViewById(R.id.train_spnCourseName)
        txtInstructor = findViewById(R.id.train_txtInstructor)
        txtHours = findViewById(R.id.train_txtHours)
        txtGrade = findViewById(R.id.train_txtGrade)
        chkApproved = findViewById(R.id.train_chkApproved)

        currentId = intent.getStringExtra(EXTRA_ID)

        spnCourseName.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                txtHours.setText(courses[position].hours.toString())
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        txtGrade.doAfterTextChanged { updateApproved() }

        loadCatalog()
    }

    private fun loadCatalog() {
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            courses = viewModel.getCourses()
            minGrade = viewModel.getMinGrade()
            spnCourseName.adapter = ArrayAdapter(
                this@TrainCrudActivity,
                android.R.layout.simple_spinner_dropdown_item,
                courses.map { it.name }
            )
            if (!currentId.isNullOrEmpty()) loadExistingData(currentId!!)
        }
    }

    private suspend fun loadExistingData(recordId: String) {
        val item = viewModel.getById(recordId)
        if (item == null) {
            Toast.makeText(this, getString(R.string.TextDataNoFound), Toast.LENGTH_SHORT).show()
            finish()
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
        val position = courses.indexOfFirst { it.name == item.courseName }
        if (position >= 0) spnCourseName.setSelection(position)
        txtInstructor.setText(item.instructor)
        txtHours.setText(item.hours.toString())
        txtGrade.setText(item.grade.toString())
        chkApproved.isChecked = item.approved
    }

    private fun updateApproved() {
        val grade = txtGrade.text.toString().toDoubleOrNull()
        chkApproved.isChecked = grade != null && grade >= minGrade
    }

    private fun showMessage(messageId: Int) {
        Toast.makeText(this, getString(messageId), Toast.LENGTH_SHORT).show()
    }

    private fun showApiError(messageId: Int) {
        val message = "${getString(messageId)}\n${viewModel.lastMessage}".trim()
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phone = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val instructor = txtInstructor.text.toString().trim()
        val gradeText = txtGrade.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
            phone.isEmpty() || email.isEmpty() || address.isEmpty() ||
            instructor.isEmpty() || gradeText.isEmpty()) {
            showMessage(R.string.train_msg_required)
            return
        }
        if (courses.isEmpty()) {
            showMessage(R.string.train_msg_no_courses)
            return
        }
        if (!id.matches(Regex("\\d{9,12}"))) {
            showMessage(R.string.train_msg_invalid_id)
            return
        }
        if (!phone.matches(Regex("\\d{8}"))) {
            showMessage(R.string.train_msg_invalid_phone)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage(R.string.train_msg_invalid_email)
            return
        }
        val grade = gradeText.toDoubleOrNull()
        if (grade == null || grade < 0.0 || grade > 100.0) {
            showMessage(R.string.train_msg_invalid_grade)
            return
        }

        val course = courses[spnCourseName.selectedItemPosition]
        val model = TrainModel(
            recordId = currentId.orEmpty(),
            id = id,
            name = name,
            firstName = firstName,
            lastName = lastName,
            phone = phone.toInt(),
            email = email,
            address = address,
            courseName = course.name,
            instructor = instructor,
            hours = course.hours,
            grade = grade,
            approved = grade >= minGrade
        )
        val isNew = currentId.isNullOrEmpty()

        util.showDialogCondition(this, getString(R.string.TextSaveQuestion)) {
            lifecycleScope.launch {
                val progress = util.showProgressDialog(this@TrainCrudActivity, getString(R.string.train_loading))
                val success = viewModel.save(model, isNew)
                progress.dismiss()
                if (success) {
                    showMessage(R.string.TextSaveSuccess)
                    finish()
                } else {
                    showApiError(R.string.TextSaveError)
                }
            }
        }
    }

    private fun doDelete() {
        val recordId = currentId
        if (recordId.isNullOrEmpty()) {
            showMessage(R.string.TextDataNoFound)
            return
        }
        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val progress = util.showProgressDialog(this@TrainCrudActivity, getString(R.string.train_loading))
                val success = viewModel.delete(recordId)
                progress.dismiss()
                if (success) {
                    showMessage(R.string.TextDeleteSuccess)
                    finish()
                } else {
                    showApiError(R.string.TextDeleteError)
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