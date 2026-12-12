package cr.ac.utn.examenI

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.domain.model.RecruModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.RecruViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RecruListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText
    private val viewModel: RecruViewModel by viewModels()

    private var allItems = emptyList<RecruModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recru_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recru_list_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvList = findViewById(R.id.recru_list_records)
        rvList.layoutManager = LinearLayoutManager(this)
        txtSearch = findViewById(R.id.recru_list_search)

        findViewById<Button>(R.id.recru_list_add).setOnClickListener {
            util.openActivity(this, RecruCrudActivity::class.java)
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
            try {
                viewModel.fetchCatalog()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showError(error)
            }
            try {
                viewModel.syncList()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showError(error)
            }
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.id.contains(query, ignoreCase = true) ||
                        it.fullName.contains(query, ignoreCase = true) ||
                        it.positionApplied.contains(query, ignoreCase = true) ||
                        it.status.contains(query, ignoreCase = true)
            }
        }
        rvList.adapter = ListAdapter(filtered, this)
    }

    private fun showError(error: Exception) {
        android.util.Log.e("RecruList", "API request failed", error)
        Toast.makeText(this, error.message ?: getString(R.string.recru_request_failed), Toast.LENGTH_LONG).show()
    }

    override fun onItemClick(obj: Identifier) {
        val record = obj as? RecruModel ?: return
        util.openActivity(this, RecruCrudActivity::class.java, EXTRA_ID, record.recordId)
    }
}
