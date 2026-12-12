package cr.ac.utn.examenI

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.AppModel
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.AppViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText
    private val viewModel: AppViewModel by viewModels()

    private var allItems = emptyList<AppModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_app_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.app_list_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvList = findViewById(R.id.app_rv_list)
        rvList.layoutManager = LinearLayoutManager(this)
        txtSearch = findViewById(R.id.app_txt_search)

        findViewById<Button>(R.id.app_btn_add).setOnClickListener {
            util.openActivity(this, AppCrudActivity::class.java)
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        lifecycleScope.launch {
            viewModel.itemsFlow.collectLatest { list ->
                allItems = list
                filterList(txtSearch.text.toString())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            appRequest(R.string.app_load_error) { viewModel.fetchCatalog() }
            appRequest(R.string.app_load_error) { viewModel.syncList() }
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                        it.specialty.contains(query, ignoreCase = true) ||
                        it.doctorName.contains(query, ignoreCase = true)
            }
        }
        rvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        val appointment = obj as AppModel
        util.openActivity(this, AppCrudActivity::class.java, EXTRA_ID, appointment.recordId)
    }
}
