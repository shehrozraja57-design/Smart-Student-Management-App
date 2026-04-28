package com.smartstudent.ui.addedit
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.smartstudent.databinding.ActivityAddEditBinding
import com.smartstudent.model.StudentDTO
import com.smartstudent.utils.Resource
import com.smartstudent.viewmodel.StudentViewModel
class AddEditActivity : AppCompatActivity() {
    private lateinit var b: ActivityAddEditBinding
    private val vm: StudentViewModel by viewModels()
    private var editId: Long? = null
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityAddEditBinding.inflate(layoutInflater)
        setContentView(b.root)
        val raw = intent.getLongExtra("id", -1L)
        editId = if (raw == -1L) null else raw
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (editId == null) "Add Student" else "Edit Student"
        b.btnSave.text = if (editId == null) "Add Student" else "Update Student"
        if (editId != null) {
            vm.loadOne(editId!!)
            vm.one.observe(this) { res -> if (res is Resource.Success) { b.etName.setText(res.data.name); b.etEmail.setText(res.data.email ?: ""); b.etCourse.setText(res.data.course ?: ""); b.etAge.setText(res.data.age?.toString() ?: "") } }
        }
        b.btnSave.setOnClickListener { trySubmit() }
        vm.save.observe(this) { res ->
            when (res) {
                is Resource.Loading -> setLoading(true)
                is Resource.Success -> { setLoading(false); Snackbar.make(b.root, if (editId == null) "Added!" else "Updated!", Snackbar.LENGTH_SHORT).show(); finish() }
                is Resource.Error -> { setLoading(false); Snackbar.make(b.root, res.message, Snackbar.LENGTH_LONG).show() }
            }
        }
    }
    private fun trySubmit() {
        val name = b.etName.text.toString().trim(); val email = b.etEmail.text.toString().trim()
        val course = b.etCourse.text.toString().trim(); val ageStr = b.etAge.text.toString().trim()
        b.tilName.error = null; b.tilEmail.error = null; b.tilAge.error = null
        var ok = true
        if (name.isEmpty()) { b.tilName.error = "Name is required"; ok = false }
        if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { b.tilEmail.error = "Invalid email"; ok = false }
        var age: Int? = null
        if (ageStr.isNotEmpty()) { age = ageStr.toIntOrNull(); if (age == null || age !in 1..120) { b.tilAge.error = "Invalid age"; ok = false } }
        if (!ok) return
        vm.saveStudent(editId, StudentDTO(name, email.ifEmpty { null }, course.ifEmpty { null }, age))
    }
    private fun setLoading(on: Boolean) {
        b.btnSave.isEnabled = !on; b.progress.visibility = if (on) View.VISIBLE else View.GONE
        b.btnSave.text = if (on) "" else if (editId == null) "Add Student" else "Update Student"
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean { if (item.itemId == android.R.id.home) { onBackPressedDispatcher.onBackPressed(); return true }; return super.onOptionsItemSelected(item) }
}