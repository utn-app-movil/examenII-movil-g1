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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.examenI.data.remote.MedRecordDto
import cr.ac.utn.examenI.domain.model.Identifier
import cr.ac.utn.examenI.util.EXTRA_ID
import cr.ac.utn.examenI.util.util
import cr.ac.utn.examenI.viewmodel.MedViewModel
import kotlinx.coroutines.launch

class MedListActivity : AppCompatActivity(), OnItemClickListener {
    private lateinit var list: RecyclerView
    private lateinit var search: EditText
    private val viewModel: MedViewModel by viewModels()
    private var records = emptyList<MedRecordDto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_med_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        list = findViewById(R.id.rvList)
        list.layoutManager = LinearLayoutManager(this)
        search = findViewById(R.id.txtSearch)
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            util.openActivity(this, MedCrudActivity::class.java)
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = filter(s.toString())
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            try {
                viewModel.fetchCatalog()
                records = viewModel.fetchRecords()
                filter(search.text.toString())
            } catch (error: Exception) {
                Toast.makeText(this@MedListActivity, error.message ?: "Could not load prescriptions", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun filter(query: String) {
        val items = records.filter {
            query.isBlank() || "${it.name} ${it.firstName} ${it.lastName} ${it.id}".contains(query, true) ||
                it.medications.any { medicine -> medicine.contains(query, true) }
        }.map { MedListItem(it.recordId, it.id, "${it.name} ${it.firstName} ${it.lastName}".trim()) }
        list.adapter = ListAdapter(items, this)
    }

    override fun onItemClick(obj: Identifier) {
        util.openActivity(this, MedCrudActivity::class.java, EXTRA_ID, obj.id)
    }

    private class MedListItem(recordId: String, private val patientId: String, private val patientName: String) : Identifier(recordId) {
        override val fullName: String get() = "$patientName ($patientId)"
    }
}
