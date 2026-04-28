package com.smartstudent.api
import com.smartstudent.model.Student
import com.smartstudent.model.StudentDTO
import retrofit2.Response
import retrofit2.http.*
interface ApiService {
    @GET("/api/students") suspend fun getAll(): Response<List<Student>>
    @GET("/api/students/{id}") suspend fun getById(@Path("id") id: Long): Response<Student>
    @POST("/api/students") suspend fun create(@Body dto: StudentDTO): Response<Student>
    @PUT("/api/students/{id}") suspend fun update(@Path("id") id: Long, @Body dto: StudentDTO): Response<Student>
    @DELETE("/api/students/{id}") suspend fun delete(@Path("id") id: Long): Response<String>
}