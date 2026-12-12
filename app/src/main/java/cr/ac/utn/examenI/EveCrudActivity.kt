package cr.ac.utn.examenI

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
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
import cr.ac.utn.examenI.data.local.CantonEntity
import cr.ac.utn.examenI.data.local.DistrictEntity
import cr.ac.utn.examenI.data.local.ProvinceEntity
import cr.ac.utn.examenI.data.remote.catalog.EveVenueCatalogItem
import cr.ac.utn.examenI.domain.model.EveModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.EveViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Locale

/**
 * Handles creating, updating, and deleting an event registration with cascading Room catalogs.
 */
class EveCrudActivity : AppCompatActivity() {

    private lateinit var txtRecordId: TextView
    private lateinit var txtId: EditText
    private lateinit var txtName: EditText
    private lateinit var txtFirstName: EditText
    private lateinit var txtLastName: EditText
    private lateinit var txtPhone: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtInstitution: EditText
    private lateinit var spnProvince: Spinner
    private lateinit var spnCanton: Spinner
    private lateinit var spnDistrict: Spinner
    private lateinit var spnVenue: Spinner
    private lateinit var txtVenueDetails: TextView
    private lateinit var txtSeatNum: EditText
    private lateinit var spnEventType: Spinner
    private lateinit var txtDateTime: EditText
    private lateinit var btnPickDateTime: Button
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button

    private val viewModel: EveViewModel by viewModels()

    private var currentRecordId: String? = null
    private var existingCreatedBy: String = ""

    private var provinces: List<ProvinceEntity> = emptyList()
    private var cantons: List<CantonEntity> = emptyList()
    private var districts: List<DistrictEntity> = emptyList()
    private var allVenues: List<EveVenueCatalogItem> = emptyList()
    private var displayedVenues: List<EveVenueCatalogItem> = emptyList()

    private var pendingProvinceName: String? = null
    private var pendingCantonName: String? = null
    private var pendingDistrictName: String? = null
    private var pendingVenueName: String? = null

    companion object {
        private val ID_REGEX = Regex("^\\d{9,12}$")
        private val PHONE_REGEX = Regex("^\\d{8}$")
        private val SEAT_REGEX = Regex("^[A-Z]{1,2}-\\d{1,3}$")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eve_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.eve_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupEventTypeSpinner()
        setupListeners()

        currentRecordId = intent.getStringExtra(EXTRA_ID)?.takeIf { it.isNotBlank() }
        initializeScreenData()
    }

    private fun bindViews() {
        txtRecordId = findViewById(R.id.eve_txtRecordId)
        txtId = findViewById(R.id.eve_txtId)
        txtName = findViewById(R.id.eve_txtName)
        txtFirstName = findViewById(R.id.eve_txtFirstName)
        txtLastName = findViewById(R.id.eve_txtLastName)
        txtPhone = findViewById(R.id.eve_txtPhone)
        txtEmail = findViewById(R.id.eve_txtEmail)
        txtAddress = findViewById(R.id.eve_txtAddress)
        txtInstitution = findViewById(R.id.eve_txtInstitution)
        spnProvince = findViewById(R.id.eve_spnProvince)
        spnCanton = findViewById(R.id.eve_spnCanton)
        spnDistrict = findViewById(R.id.eve_spnDistrict)
        spnVenue = findViewById(R.id.eve_spnVenue)
        txtVenueDetails = findViewById(R.id.eve_txtVenueDetails)
        txtSeatNum = findViewById(R.id.eve_txtSeatNum)
        spnEventType = findViewById(R.id.eve_spnEventType)
        txtDateTime = findViewById(R.id.eve_txtDateTime)
        btnPickDateTime = findViewById(R.id.eve_btnPickDateTime)
        btnSave = findViewById(R.id.eve_btnSave)
        btnDelete = findViewById(R.id.eve_btnDelete)
    }

    private fun setupEventTypeSpinner() {
        val types = resources.getStringArray(R.array.eve_event_types).toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnEventType.adapter = adapter
    }

    private fun setupListeners() {
        btnPickDateTime.setOnClickListener { openDateTimePicker() }
        btnSave.setOnClickListener { doSave() }
        btnDelete.setOnClickListener { doDelete() }

        spnProvince.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedProvince = provinces.getOrNull(position) ?: return
                lifecycleScope.launch { loadCantons(selectedProvince.id) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        spnCanton.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCanton = cantons.getOrNull(position) ?: return
                lifecycleScope.launch { loadDistricts(selectedCanton.id) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        spnDistrict.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterVenuesByLocation()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        spnVenue.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateVenueDetailsLabel(displayedVenues.getOrNull(position))
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun initializeScreenData() {
        lifecycleScope.launch {
            val loadingDialog = util.showProgressDialog(
                this@EveCrudActivity,
                getString(R.string.eve_loading_catalog)
            )
            try {
                viewModel.fetchCatalog()
                provinces = viewModel.getProvinces()
                allVenues = viewModel.getVenueCatalog()

                val existingItem = currentRecordId?.let { viewModel.getById(it) }
                if (existingItem != null) {
                    populateExistingFields(existingItem)
                } else {
                    txtDateTime.setText(util.formatDateTime(LocalDateTime.now().plusDays(1)))
                    btnDelete.visibility = View.GONE
                    txtRecordId.visibility = View.GONE
                }

                if (allVenues.isEmpty()) {
                    showToast(getString(R.string.eve_error_catalog_empty))
                }
                bindProvincesSpinner()
            } finally {
                if (loadingDialog.isShowing) {
                    loadingDialog.dismiss()
                }
            }
        }
    }

    private fun populateExistingFields(item: EveModel) {
        currentRecordId = item.recordId.ifBlank { item.id }
        existingCreatedBy = item.createdBy

        txtRecordId.visibility = View.VISIBLE
        txtRecordId.text = getString(R.string.eve_label_record_id, currentRecordId)
        btnDelete.visibility = View.VISIBLE

        txtId.setText(item.id)
        txtName.setText(item.name)
        txtFirstName.setText(item.firstName)
        txtLastName.setText(item.lastName)
        txtPhone.setText(if (item.phone > 0) item.phone.toString().padStart(8, '0') else "")
        txtEmail.setText(item.email)
        txtAddress.setText(item.address)
        txtInstitution.setText(item.institution)
        txtSeatNum.setText(item.seatNumber)
        txtDateTime.setText(item.eventDateTime)

        selectEventType(item.eventType)

        val matchedVenue = allVenues.firstOrNull { it.name.equals(item.venue, ignoreCase = true) }
        pendingVenueName = matchedVenue?.name ?: item.venue
        pendingProvinceName = matchedVenue?.province?.ifBlank { item.province } ?: item.province
        pendingCantonName = matchedVenue?.canton?.ifBlank { item.canton } ?: item.canton
        pendingDistrictName = matchedVenue?.district?.ifBlank { item.district } ?: item.district
    }

    private fun selectEventType(eventType: String) {
        val types = resources.getStringArray(R.array.eve_event_types)
        val index = types.indexOfFirst { it.equals(eventType.trim(), ignoreCase = true) }
        if (index >= 0) {
            spnEventType.setSelection(index)
        }
    }

    private fun bindProvincesSpinner() {
        val provinceNames = provinces.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, provinceNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnProvince.adapter = adapter

        if (provinces.isEmpty()) {
            filterVenuesByLocation()
            return
        }

        val targetName = pendingProvinceName
        pendingProvinceName = null
        val targetIndex = if (!targetName.isNullOrBlank()) {
            provinces.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
        } else {
            -1
        }
        if (targetIndex >= 0) {
            spnProvince.setSelection(targetIndex)
        } else {
            lifecycleScope.launch { loadCantons(provinces.first().id) }
        }
    }

    private suspend fun loadCantons(provinceId: String) {
        cantons = viewModel.getCantons(provinceId)
        val cantonNames = cantons.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cantonNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnCanton.adapter = adapter

        if (cantons.isEmpty()) {
            districts = emptyList()
            spnDistrict.adapter = null
            filterVenuesByLocation()
            return
        }

        val targetName = pendingCantonName
        pendingCantonName = null
        val targetIndex = if (!targetName.isNullOrBlank()) {
            cantons.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
        } else {
            -1
        }
        if (targetIndex >= 0) {
            spnCanton.setSelection(targetIndex)
        } else {
            loadDistricts(cantons.first().id)
        }
    }

    private suspend fun loadDistricts(cantonId: String) {
        districts = viewModel.getDistricts(cantonId)
        val districtNames = districts.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, districtNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnDistrict.adapter = adapter

        val targetName = pendingDistrictName
        pendingDistrictName = null
        val targetIndex = if (!targetName.isNullOrBlank()) {
            districts.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
        } else {
            -1
        }
        if (targetIndex >= 0) {
            spnDistrict.setSelection(targetIndex)
        }
        filterVenuesByLocation()
    }

    private fun filterVenuesByLocation() {
        val selectedProvince = provinces.getOrNull(spnProvince.selectedItemPosition)?.name.orEmpty()
        val selectedCanton = cantons.getOrNull(spnCanton.selectedItemPosition)?.name.orEmpty()
        val selectedDistrict = districts.getOrNull(spnDistrict.selectedItemPosition)?.name.orEmpty()

        val exactDistrictMatches = allVenues.filter {
            it.province.equals(selectedProvince, ignoreCase = true) &&
                it.canton.equals(selectedCanton, ignoreCase = true) &&
                it.district.equals(selectedDistrict, ignoreCase = true)
        }
        val cantonMatches = if (exactDistrictMatches.isEmpty()) {
            allVenues.filter {
                it.province.equals(selectedProvince, ignoreCase = true) &&
                    it.canton.equals(selectedCanton, ignoreCase = true)
            }
        } else {
            emptyList()
        }
        val provinceMatches = if (exactDistrictMatches.isEmpty() && cantonMatches.isEmpty()) {
            allVenues.filter { it.province.equals(selectedProvince, ignoreCase = true) }
        } else {
            emptyList()
        }

        val showingFallbackAll = exactDistrictMatches.isEmpty() &&
            cantonMatches.isEmpty() &&
            provinceMatches.isEmpty()

        displayedVenues = when {
            exactDistrictMatches.isNotEmpty() -> exactDistrictMatches
            cantonMatches.isNotEmpty() -> cantonMatches
            provinceMatches.isNotEmpty() -> provinceMatches
            else -> allVenues
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            displayedVenues.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnVenue.adapter = adapter

        val targetVenue = pendingVenueName
        if (!targetVenue.isNullOrBlank()) {
            val venueIndex = displayedVenues.indexOfFirst { it.name.equals(targetVenue, ignoreCase = true) }
            if (venueIndex >= 0) {
                pendingVenueName = null
                spnVenue.setSelection(venueIndex)
            }
        }

        if (showingFallbackAll && displayedVenues.isNotEmpty()) {
            txtVenueDetails.text = getString(R.string.eve_no_venues_for_location)
        } else {
            updateVenueDetailsLabel(displayedVenues.getOrNull(spnVenue.selectedItemPosition))
        }
    }

    private fun updateVenueDetailsLabel(venue: EveVenueCatalogItem?) {
        if (venue == null) {
            txtVenueDetails.text = ""
            return
        }
        txtVenueDetails.text = getString(
            R.string.eve_venue_details_format,
            venue.province,
            venue.canton,
            venue.district,
            venue.capacity
        )
    }

    private fun openDateTimePicker() {
        val currentDt = util.parseStringToDateTimeModern(txtDateTime.text.toString())
            ?: LocalDateTime.now().plusDays(1)

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        val picked = LocalDateTime.of(year, month + 1, dayOfMonth, hourOfDay, minute)
                        txtDateTime.setText(util.formatDateTime(picked))
                    },
                    currentDt.hour,
                    currentDt.minute,
                    true
                ).show()
            },
            currentDt.year,
            currentDt.monthValue - 1,
            currentDt.dayOfMonth
        ).show()
    }

    private fun doSave() {
        val id = txtId.text.toString().trim()
        val name = txtName.text.toString().trim()
        val firstName = txtFirstName.text.toString().trim()
        val lastName = txtLastName.text.toString().trim()
        val phoneText = txtPhone.text.toString().trim()
        val email = txtEmail.text.toString().trim().lowercase(Locale.ROOT)
        val address = txtAddress.text.toString().trim()
        val institution = txtInstitution.text.toString().trim()
        val selectedVenue = displayedVenues.getOrNull(spnVenue.selectedItemPosition)
        val seat = txtSeatNum.text.toString().trim().uppercase(Locale.ROOT)
        val eventType = spnEventType.selectedItem?.toString()?.trim().orEmpty()
        val dateTimeStr = txtDateTime.text.toString().trim()

        if (!validateInputs(
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phoneText = phoneText,
                email = email,
                address = address,
                institution = institution,
                selectedVenue = selectedVenue,
                seat = seat,
                eventType = eventType,
                dateTimeStr = dateTimeStr
            )
        ) {
            return
        }

        val venue = selectedVenue!!
        val isNew = currentRecordId.isNullOrEmpty()
        val excludeId = currentRecordId.orEmpty()

        lifecycleScope.launch {
            val seatConflict = viewModel.findSeatConflict(venue.name, dateTimeStr, seat, excludeId)
            if (seatConflict != null) {
                showToast(getString(R.string.eve_error_duplicate_seat, seat))
                return@launch
            }

            val personConflict = viewModel.findPersonEventConflict(id, venue.name, dateTimeStr, excludeId)
            if (personConflict != null) {
                showToast(getString(R.string.eve_error_duplicate_person))
                return@launch
            }

            val model = EveModel(
                recordId = excludeId,
                id = id,
                name = name,
                firstName = firstName,
                lastName = lastName,
                phone = phoneText.toIntOrNull() ?: 0,
                email = email,
                address = address,
                institution = institution,
                venue = venue.name,
                seatNumber = seat,
                eventType = eventType,
                eventDateTime = dateTimeStr,
                province = venue.province,
                canton = venue.canton,
                district = venue.district,
                createdBy = existingCreatedBy
            )

            val progressDialog = util.showProgressDialog(this@EveCrudActivity, getString(R.string.TextSave))
            val success = try {
                viewModel.save(model, isNew)
            } finally {
                if (progressDialog.isShowing) progressDialog.dismiss()
            }

            if (success) {
                showToast(getString(R.string.TextSaveSuccess))
                finish()
            } else {
                val errorMsg = viewModel.getLastErrorMessage()
                    ?: getString(R.string.TextSaveError)
                showToast(errorMsg)
            }
        }
    }

    private fun validateInputs(
        id: String,
        name: String,
        firstName: String,
        lastName: String,
        phoneText: String,
        email: String,
        address: String,
        institution: String,
        selectedVenue: EveVenueCatalogItem?,
        seat: String,
        eventType: String,
        dateTimeStr: String
    ): Boolean {
        if (id.isEmpty() || name.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
            phoneText.isEmpty() || email.isEmpty() || address.isEmpty() ||
            institution.isEmpty() || seat.isEmpty() || dateTimeStr.isEmpty()
        ) {
            showToast(getString(R.string.eve_error_required_fields))
            return false
        }

        if (!ID_REGEX.matches(id)) {
            showToast(getString(R.string.eve_error_invalid_id))
            return false
        }

        if (!PHONE_REGEX.matches(phoneText)) {
            showToast(getString(R.string.eve_error_invalid_phone))
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast(getString(R.string.eve_error_invalid_email))
            return false
        }

        if (selectedVenue == null) {
            showToast(getString(R.string.eve_error_no_venue))
            return false
        }

        if (!SEAT_REGEX.matches(seat)) {
            showToast(getString(R.string.eve_error_invalid_seat))
            return false
        }

        if (eventType.isEmpty()) {
            showToast(getString(R.string.eve_error_no_event_type))
            return false
        }

        val parsedDateTime = util.parseStringToDateTimeModern(dateTimeStr)
        if (parsedDateTime == null) {
            showToast(getString(R.string.eve_error_invalid_date_time))
            return false
        }

        if (!parsedDateTime.isAfter(LocalDateTime.now())) {
            showToast(getString(R.string.eve_error_past_date_time))
            return false
        }

        return true
    }

    private fun doDelete() {
        val targetRecordId = currentRecordId
        if (targetRecordId.isNullOrBlank()) {
            showToast(getString(R.string.eve_error_missing_record_id))
            return
        }

        util.showDialogCondition(this, getString(R.string.TextDeleteQuestion)) {
            lifecycleScope.launch {
                val progressDialog = util.showProgressDialog(this@EveCrudActivity, getString(R.string.TextDelete))
                val success = try {
                    viewModel.delete(targetRecordId)
                } finally {
                    if (progressDialog.isShowing) progressDialog.dismiss()
                }

                if (success) {
                    showToast(getString(R.string.TextDeleteSuccess))
                    finish()
                } else {
                    val errorMsg = viewModel.getLastErrorMessage()
                        ?: getString(R.string.TextDeleteError)
                    showToast(errorMsg)
                }
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        menu?.findItem(R.id.mnu_delete)?.isVisible = !currentRecordId.isNullOrBlank()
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
