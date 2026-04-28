package com.smartstudent.ui.detail
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.smartstudent.databinding.ActivityDetailBinding
import com.smartstudent.ui.addedit.AddEditActivity
import com.smartstudent.utils.Resource
import com.smartstudent.viewmodel.StudentViewModel
class DetailActivity : AppCompatActivity() {
    private lateinit var b: ActivityDetailBinding
    private val vm: StudentViewModel by viewModels()
    private var sid = -1L
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        sid = intent.getLongExtra("id", -1L)
        if (sid == -1L) { finish(); return }
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Student Detail"
        b.btnEdit.setOnClickListener { startActivity(Intent(this, AddEditActivity::class.java).putExtra("id", sid)) }
        b.btnDelete.setOnClickListener { AlertDialog.Builder(this).setTitle("Delete").setMessage("Are you sure?").setPositiveButton("Delete") { _, _ -> vm.deleteStudent(sid) }.setNegativeButton("Cancel", null).show() }
        vm.one.observe(this) { res ->
            when (res) {
                is Resource.Loading -> { b.progress.visibility = View.VISIBLE; b.content.visibility = View.GONE }
                is Resource.Success -> {
                    b.progress.visibility = View.GONE; b.content.visibility = View.VISIBLE
                    val st = res.data; b.cardAvatar.setCardBackgroundColor(st.avatarColor()); b.tvInitials.text = st.initials()
                    b.tvName.text = st.name; b.tvId.text = "ID: #${st.id}"; b.tvEmail.text = st.email ?: "Not provided"
                    b.tvCourse.text = st.course ?: "Not provided"; b.tvAge.text = if (st.age != null) "${st.age} years" else "Not provided"
                }
                is Resource.Error -> { b.progress.visibility = View.GONE; Snackbar.make(b.root, res.message, Snackbar.LENGTH_SHORT).show() }
            }
        }
        vm.del.observe(this) { res -> if (res is Resource.Success) { finish() }; if (res is Resource.Error) Snackbar.make(b.root, res.message, Snackbar.LENGTH_SHORT).show() }
    }
    override fun onResume() { super.onResume(); vm.loadOne(sid) }
    override fun onOptionsItemSelected(item: MenuItem): Boolean { if (item.itemId == android.R.id.home) { onBackPressedDispatcher.onBackPressed(); return true }; return super.onOptionsItemSelected(item) }
}