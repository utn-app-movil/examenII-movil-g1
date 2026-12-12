package cr.ac.utn.examenI

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.EveModel
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.EveViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Displays the list of event registrations synced from the REST API and Room database.
 */
class EveListActivity : AppCompatActivity(), OnItemClickListener {

    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText
    private lateinit var txtEmptyState: TextView
    private lateinit var btnAdd: Button

    private val viewModel: EveViewModel by viewModels()
    private var allItems: List<EveModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eve_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.eve_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupListeners()
        observeRegistrations()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            viewModel.syncList()
        }
    }

    private fun bindViews() {
        rvList = findViewById(R.id.eve_rvList)
        rvList.layoutManager = LinearLayoutManager(this)
        txtSearch = findViewById(R.id.eve_txtSearch)
        txtEmptyState = findViewById(R.id.eve_txtEmptyState)
        btnAdd = findViewById(R.id.eve_btnAdd)
    }

    private fun setupListeners() {
        btnAdd.setOnClickListener {
            util.openActivity(this, EveCrudActivity::class.java)
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun observeRegistrations() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.itemsFlow.collectLatest { list ->
                    allItems = list
                    filterList(txtSearch.text.toString())
                }
            }
        }
    }

    private fun filterList(query: String) {
        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.id.contains(trimmed, ignoreCase = true) ||
                    item.recordId.contains(trimmed, ignoreCase = true) ||
                    item.fullName.contains(trimmed, ignoreCase = true) ||
                    item.venue.contains(trimmed, ignoreCase = true) ||
                    item.eventType.contains(trimmed, ignoreCase = true) ||
                    item.institution.contains(trimmed, ignoreCase = true) ||
                    item.seatNumber.contains(trimmed, ignoreCase = true)
            }
        }
        txtEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        rvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        val eveModel = obj as? EveModel
        val targetRecordId = eveModel?.recordId?.takeIf { it.isNotBlank() } ?: obj.id
        util.openActivity(this, EveCrudActivity::class.java, EXTRA_ID, targetRecordId)
    }
}
