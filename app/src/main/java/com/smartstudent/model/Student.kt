package com.smartstudent.model
import com.google.gson.annotations.SerializedName
data class Student(
    @SerializedName("id")     val id: Long = 0,
    @SerializedName("name")   val name: String = "",
    @SerializedName("email")  val email: String? = null,
    @SerializedName("course") val course: String? = null,
    @SerializedName("age")    val age: Int? = null
) {
    fun initials(): String {
        val p = name.trim().split(" ").filter { it.isNotEmpty() }
        return when {
            p.size >= 2 -> "${p[0][0].uppercaseChar()}${p[1][0].uppercaseChar()}"
            p.size == 1 -> p[0][0].uppercaseChar().toString()
            else -> "?"
        }
    }
    fun avatarColor(): Int {
        val c = listOf(0xFF1565C0L,0xFF2E7D32L,0xFFC62828L,0xFF6A1B9AL,0xFFE65100L,0xFF00695CL,0xFF4527A0L,0xFF283593L)
        return c[Math.abs(name.hashCode()) % c.size].toInt()
    }
}
data class StudentDTO(
    @SerializedName("name")   val name: String,
    @SerializedName("email")  val email: String?,
    @SerializedName("course") val course: String?,
    @SerializedName("age")    val age: Int?
)