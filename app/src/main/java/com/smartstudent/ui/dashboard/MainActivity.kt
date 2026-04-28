package com.smartstudent.ui.dashboard
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartstudent.adapter.StudentAdapter
import com.smartstudent.databinding.ActivityMainBinding
import com.smartstudent.ui.addedit.AddEditActivity
import com.smartstudent.ui.detail.DetailActivity
import com.smartstudent.ui.students.StudentsActivity
import com.smartstudent.utils.Resource
import com.smartstudent.viewmodel.StudentViewModel
class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private val vm: StudentViewModel by viewModels()
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Setup recent students recycler
        adapter = StudentAdapter(
            onClick = { st ->
                startActivity(Intent(this, DetailActivity::class.java).putExtra("id", st.id))
            },
            onSwipe = { _, _ -> }
        )
        b.rvRecent.layoutManager = LinearLayoutManager(this)
        b.rvRecent.adapter = adapter

        // Button clicks
        b.fabAdd.setOnClickListener { startActivity(Intent(this, AddEditActivity::class.java)) }
        b.btnViewAll.setOnClickListener { startActivity(Intent(this, StudentsActivity::class.java)) }
        b.cardTotal.setOnClickListener { startActivity(Intent(this, StudentsActivity::class.java)) }
        b.cardCourses.setOnClickListener { startActivity(Intent(this, StudentsActivity::class.java)) }

        // Observe all students
        vm.all.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    b.shimmer.startShimmer()
                    b.shimmer.visibility = View.VISIBLE
                    b.scroll.visibility = View.GONE
                }
                is Resource.Success -> {
                    b.shimmer.stopShimmer()
                    b.shimmer.visibility = View.GONE
                    b.scroll.visibility = View.VISIBLE

                    // Update stats
                    b.tvTotal.text = vm.totalCount().toString()
                    b.tvCourses.text = vm.coursesCount().toString()

                    // Update recent students
                    val recent = vm.recent3()
                    if (recent.isEmpty()) {
                        b.tvNoRecent.visibility = View.VISIBLE
                        b.rvRecent.visibility = View.GONE
                        b.tvNoRecent.text = "No students yet. Tap + to add one!"
                    } else {
                        b.tvNoRecent.visibility = View.GONE
                        b.rvRecent.visibility = View.VISIBLE
                        adapter.submitList(recent)
                    }
                }
                is Resource.Error -> {
                    b.shimmer.stopShimmer()
                    b.shimmer.visibility = View.GONE
                    b.scroll.visibility = View.VISIBLE
                    b.tvTotal.text = "0"
                    b.tvCourses.text = "0"
                    b.tvNoRecent.visibility = View.VISIBLE
                    b.tvNoRecent.text = res.message
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.loadAll()
    }
}