
package cr.ac.utn.examenI

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.domain.model.VacModel
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.VacViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class VacListActivity : AppCompatActivity(), OnItemClickListener {

    private lateinit var rvList: RecyclerView
    private lateinit var txtSearch: EditText

    private val viewModel: VacViewModel by viewModels()
    private var allItems = emptyList<VacModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_vac_list)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        rvList = findViewById(R.id.rvList)
        txtSearch = findViewById(R.id.txtSearch)

        rvList.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            util.openActivity(this, VacCrudActivity::class.java)
        }

        txtSearch.doAfterTextChanged {
            filterList(it.toString())
        }

        lifecycleScope.launch {
            viewModel.itemsFlow.collect { list ->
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Catalog request failed", e)
            }

            try {
                viewModel.syncList()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "List request failed", e)
            }
        }
    }

    private fun filterList(query: String) {
        val filtered = allItems.filter {
            it.id.contains(query, ignoreCase = true) ||
                    it.fullName.contains(query, ignoreCase = true) ||
                    it.vaccineName.contains(query, ignoreCase = true) ||
                    it.manufacturer.contains(query, ignoreCase = true)
        }

        rvList.adapter = ListAdapter(filtered, this)
    }

    override fun onItemClick(obj: Identifier) {
        val item = obj as? VacModel ?: return

        if (item.recordId.isBlank()) return

        util.openActivity(
            this,
            VacCrudActivity::class.java,
            EXTRA_ID,
            item.recordId
        )
    }

    companion object {
        private const val TAG = "VacListActivity"
    }
}
