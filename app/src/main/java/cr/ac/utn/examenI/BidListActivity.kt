package cr.ac.utn.examenI

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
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
import cr.ac.utn.examenI.domain.model.BidModel
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.BidViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BidListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText
    private val viewModel: BidViewModel by viewModels()

    private var allItems = emptyList<BidModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bid_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvList = findViewById(R.id.rvList)
        rvList.layoutManager = LinearLayoutManager(this)
        txtSearch = findViewById(R.id.txtSearch)

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            util.openActivity(this, BidCrudActivity::class.java)
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.itemsFlow.collectLatest { list ->
                    allItems = list
                    filterList(txtSearch.text.toString())
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            try {
                viewModel.syncList()
            } catch (e: Exception) {
                Toast.makeText(this@BidListActivity, R.string.bid_error_load, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                        it.articleCode.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }
        rvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        val key = (obj as? BidModel)?.recordId?.ifEmpty { obj.id } ?: obj.id
        util.openActivity(this, BidCrudActivity::class.java, EXTRA_ID, key)
    }
}
