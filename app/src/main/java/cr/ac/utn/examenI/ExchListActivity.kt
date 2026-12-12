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
import cr.ac.utn.examenI.domain.model.ExchModel
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.ExchViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ExchListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText
    private val viewModel: ExchViewModel by viewModels()

    private var allItems = emptyList<ExchModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exch_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvList = findViewById(R.id.rvList)
        rvList.layoutManager = LinearLayoutManager(this)
        txtSearch = findViewById(R.id.txtSearch)

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            util.openActivity(this, ExchCrudActivity::class.java)
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        lifecycleScope.launch {
            viewModel.syncCatalog()
            viewModel.loadRemoteExchanges()
        }

        lifecycleScope.launch {
            viewModel.remoteItems.collectLatest { list ->
                allItems = list
                filterList(txtSearch.text.toString())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            viewModel.syncCatalog()
            viewModel.loadRemoteExchanges()
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                        it.currencyType.contains(query, ignoreCase = true) ||
                        it.bank.contains(query, ignoreCase = true)
            }
        }
        rvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        util.openActivity(this, ExchCrudActivity::class.java, EXTRA_ID, obj.id)
    }
}
