package com.smartstudent.ui.students
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.smartstudent.R
import com.smartstudent.adapter.StudentAdapter
import com.smartstudent.databinding.ActivityStudentsBinding
import com.smartstudent.model.Student
import com.smartstudent.ui.addedit.AddEditActivity
import com.smartstudent.ui.detail.DetailActivity
import com.smartstudent.utils.Resource
import com.smartstudent.viewmodel.StudentViewModel
class StudentsActivity : AppCompatActivity() {
    private lateinit var b: ActivityStudentsBinding
    private val vm: StudentViewModel by viewModels()
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityStudentsBinding.inflate(layoutInflater)
        setContentView(b.root)

        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "All Students"

        // Setup RecyclerView
        adapter = StudentAdapter(
            onClick = { st ->
                startActivity(Intent(this, DetailActivity::class.java).putExtra("id", st.id))
            },
            onSwipe = { st, pos -> confirmDelete(st, pos) }
        )
        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        adapter.swipeHelper().attachToRecyclerView(b.rv)

        // Swipe refresh
        b.swipe.setColorSchemeResources(R.color.colorPrimary)
        b.swipe.setOnRefreshListener { vm.loadAll() }

        // FAB
        b.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

        // Search
        b.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b2: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b2: Int, c: Int) {
                vm.search(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Observe loading state
        vm.all.observe(this) { res ->
            b.swipe.isRefreshing = false
            when (res) {
                is Resource.Loading -> {
                    b.shimmer.startShimmer()
                    b.shimmer.visibility = View.VISIBLE
                    b.rv.visibility = View.GONE
                    b.layoutEmpty.visibility = View.GONE
                }
                is Resource.Success -> {
                    b.shimmer.stopShimmer()
                    b.shimmer.visibility = View.GONE
                }
                is Resource.Error -> {
                    b.shimmer.stopShimmer()
                    b.shimmer.visibility = View.GONE
                    Snackbar.make(b.root, res.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }

        // Observe filtered list - THIS is what shows data on screen
        vm.filtered.observe(this) { list ->
            android.util.Log.d("DEBUG", "Filtered list received: ${list.size} students")
            if (list.isEmpty()) {
                b.rv.visibility = View.GONE
                b.layoutEmpty.visibility = View.VISIBLE
            } else {
                b.layoutEmpty.visibility = View.GONE
                b.rv.visibility = View.VISIBLE
                adapter.submitList(list)
                b.rv.scrollToPosition(0)
            }
        }

        // Observe delete
        vm.del.observe(this) { res ->
            when (res) {
                is Resource.Success -> vm.loadAll()
                is Resource.Error -> Snackbar.make(b.root, res.message, Snackbar.LENGTH_SHORT).show()
                else -> {}
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.loadAll()
    }

    private fun confirmDelete(st: Student, pos: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Delete ${st.name}?")
            .setPositiveButton("Delete") { _, _ ->
                adapter.removeAt(pos)
                vm.deleteStudent(st.id)
                Snackbar.make(b.root, "${st.name} deleted", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") { adapter.restoreAt(st, pos) }
                    .show()
            }
            .setNegativeButton("Cancel") { _, _ -> adapter.restoreAt(st, pos) }
            .setOnCancelListener { adapter.restoreAt(st, pos) }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_students, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            R.id.sort_az -> { vm.sortAZ(); true }
            R.id.sort_za -> { vm.sortZA(); true }
            R.id.sort_id -> { vm.sortId(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}