package com.smartstudent.adapter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.smartstudent.databinding.ItemStudentBinding
import com.smartstudent.model.Student
class StudentAdapter(
    private val onClick: (Student) -> Unit,
    private val onSwipe: (Student, Int) -> Unit
) : RecyclerView.Adapter<StudentAdapter.VH>() {
    private val items = mutableListOf<Student>()
    inner class VH(val b: ItemStudentBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, v: Int) = VH(ItemStudentBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, pos: Int) {
        val s = items[pos]
        with(h.b) {
            cardAvatar.setCardBackgroundColor(s.avatarColor())
            tvInitials.text = s.initials()
            tvName.text = s.name
            tvCourse.text = s.course ?: "No Course"
            tvEmail.text = s.email ?: "No Email"
            tvId.text = "#${s.id}"
            tvAge.text = if (s.age != null) "Age ${s.age}" else ""
            root.setOnClickListener { onClick(s) }
        }
    }
    fun submitList(list: List<Student>) { items.clear(); items.addAll(list); notifyDataSetChanged() }
    fun removeAt(pos: Int) { if (pos in items.indices) { items.removeAt(pos); notifyItemRemoved(pos) } }
    fun restoreAt(s: Student, pos: Int) { items.add(pos.coerceAtMost(items.size), s); notifyItemInserted(pos) }
    fun getAt(pos: Int): Student = items[pos]
    fun swipeHelper(): ItemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
        override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
        override fun onSwiped(vh: RecyclerView.ViewHolder, d: Int) { val p = vh.adapterPosition; if (p != RecyclerView.NO_ID.toInt()) onSwipe(getAt(p), p) }
        override fun onChildDraw(c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder, dX: Float, dY: Float, s: Int, a: Boolean) {
            val v = vh.itemView; c.drawRect(v.right + dX, v.top.toFloat(), v.right.toFloat(), v.bottom.toFloat(), Paint().apply { color = Color.parseColor("#EF5350") })
            super.onChildDraw(c, rv, vh, dX, dY, s, a)
        }
    })
}