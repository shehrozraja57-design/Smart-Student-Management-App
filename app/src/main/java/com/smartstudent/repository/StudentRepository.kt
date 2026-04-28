package com.smartstudent.repository
import com.smartstudent.api.RetrofitClient
import com.smartstudent.model.Student
import com.smartstudent.model.StudentDTO
import com.smartstudent.utils.Resource
class StudentRepository {
    private val api = RetrofitClient.api

    suspend fun getAll(): Resource<List<Student>> {
        return try {
            val r = api.getAll()
            if (r.isSuccessful) Resource.Success(r.body() ?: emptyList())
            else Resource.Error("Server error: ${r.code()}")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error")
        }
    }

    suspend fun getById(id: Long): Resource<Student> {
        return try {
            val r = api.getById(id)
            if (r.isSuccessful && r.body() != null) Resource.Success(r.body()!!)
            else Resource.Error("Not found")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error")
        }
    }

    suspend fun create(dto: StudentDTO): Resource<Student> {
        return try {
            val r = api.create(dto)
            if (r.isSuccessful && r.body() != null) Resource.Success(r.body()!!)
            else Resource.Error("Create failed: ${r.code()}")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error")
        }
    }

    suspend fun update(id: Long, dto: StudentDTO): Resource<Student> {
        return try {
            val r = api.update(id, dto)
            if (r.isSuccessful && r.body() != null) Resource.Success(r.body()!!)
            else Resource.Error("Update failed: ${r.code()}")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error")
        }
    }

    suspend fun delete(id: Long): Resource<String> {
        return try {
            val r = api.delete(id)
            if (r.isSuccessful) Resource.Success("Deleted")
            else Resource.Error("Delete failed: ${r.code()}")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error")
        }
    }
}