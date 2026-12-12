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
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.domain.model.PhaModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.PhaViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PhaListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var phaRvList: RecyclerView
    private lateinit var phaTxtSearch: EditText
    private val viewModel: PhaViewModel by viewModels()

    private var allItems = emptyList<PhaModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pha_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        phaRvList = findViewById(R.id.pha_rvList)
        phaRvList.layoutManager = LinearLayoutManager(this)
        phaTxtSearch = findViewById(R.id.pha_txtSearch)

        findViewById<Button>(R.id.pha_btnAdd).setOnClickListener {
            util.openActivity(this, PhaCrudActivity::class.java)
        }

        phaTxtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        lifecycleScope.launch {
            viewModel.itemsFlow.collectLatest { list ->
                allItems = list
                filterList(phaTxtSearch.text.toString())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            viewModel.fetchCatalog()
            viewModel.syncList()
        }
    }

    private fun filterList(query: String) {
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.lastName.contains(query, ignoreCase = true) ||
                        it.id.contains(query, ignoreCase = true) ||
                        it.recordId.contains(query, ignoreCase = true)
            }
        }
        phaRvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        if (obj is PhaModel) {
            util.openActivity(this, PhaCrudActivity::class.java, EXTRA_ID, obj.recordId)
        }
    }
}
