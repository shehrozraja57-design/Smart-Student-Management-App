package com.smartstudent.viewmodel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartstudent.model.Student
import com.smartstudent.model.StudentDTO
import com.smartstudent.repository.StudentRepository
import com.smartstudent.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StudentViewModel : ViewModel() {
    private val repo = StudentRepository()

    private val _all = MutableLiveData<Resource<List<Student>>>()
    val all: LiveData<Resource<List<Student>>> = _all

    private val _one = MutableLiveData<Resource<Student>>()
    val one: LiveData<Resource<Student>> = _one

    private val _save = MutableLiveData<Resource<Student>>()
    val save: LiveData<Resource<Student>> = _save

    private val _del = MutableLiveData<Resource<String>>()
    val del: LiveData<Resource<String>> = _del

    private val _filtered = MutableLiveData<List<Student>>()
    val filtered: LiveData<List<Student>> = _filtered

    private var master: List<Student> = emptyList()
    private var query = ""

    fun loadAll() {
        _all.value = Resource.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = repo.getAll()
            withContext(Dispatchers.Main) {
                _all.value = result
                if (result is Resource.Success) {
                    master = result.data
                    android.util.Log.d("DEBUG_VM", "Loaded ${master.size} students")
                    applyFilter()
                }
            }
        }
    }

    fun loadOne(id: Long) {
        _one.value = Resource.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = repo.getById(id)
            withContext(Dispatchers.Main) { _one.value = result }
        }
    }

    fun saveStudent(id: Long?, dto: StudentDTO) {
        _save.value = Resource.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = if (id == null) repo.create(dto) else repo.update(id, dto)
            withContext(Dispatchers.Main) { _save.value = result }
        }
    }

    fun deleteStudent(id: Long) {
        _del.value = Resource.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = repo.delete(id)
            withContext(Dispatchers.Main) { _del.value = result }
        }
    }

    fun search(q: String) { query = q; applyFilter() }
    fun sortAZ() { _filtered.value = (_filtered.value ?: master).sortedBy { it.name } }
    fun sortZA() { _filtered.value = (_filtered.value ?: master).sortedByDescending { it.name } }
    fun sortId() { _filtered.value = (_filtered.value ?: master).sortedBy { it.id } }
    fun totalCount() = master.size
    fun coursesCount() = master.mapNotNull { it.course }.distinct().size
    fun recent3() = master.takeLast(3).reversed()

    private fun applyFilter() {
        _filtered.value = if (query.isEmpty()) master.toList()
        else {
            val lower = query.lowercase()
            master.filter {
                it.name.lowercase().contains(lower) ||
                        it.email?.lowercase()?.contains(lower) == true ||
                        it.course?.lowercase()?.contains(lower) == true ||
                        it.id.toString() == lower
            }
        }
    }
}