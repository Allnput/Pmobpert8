package com.example.pmobpert8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.example.pmobpert8.databinding.ItemTaskBinding

class TasksAdapter(
    private val tasks: List<Tasks>,
    private val tasksRef: DatabaseReference,
    private val activity: MainActivity
) :
    RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.binding.tvTitle.text = task.title
        holder.binding.tvDeskripsi.text = task.deskripsi
        holder.binding.tvDeadline.text = task.deadline
        holder.binding.cbTaskStatus.isChecked = task.isCompleted

        applyCompletionStyle(holder.binding, task.isCompleted)

        holder.binding.cbTaskStatus.setOnClickListener {
            task.id?.let { id ->
                val newCompletedState = holder.binding.cbTaskStatus.isChecked
                tasksRef.child(id).child("isCompleted").setValue(newCompletedState)
            }
        }

        holder.binding.ivDeleteTask.setOnClickListener {
            task.id?.let { id ->
                tasksRef.child(id).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(activity, "Tugas dihapus!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(activity, "Gagal menghapus tugas!", Toast.LENGTH_SHORT)
                            .show()
                    }
            }
        }

        holder.binding.root.setOnClickListener {
            task.id?.let {
                val dialog = EditTaskDialog(activity, tasksRef, task)
                dialog.show()
            }
        }
    }

    private fun applyCompletionStyle(binding: ItemTaskBinding, isCompleted: Boolean) {
        val context = binding.root.context

        if (isCompleted) {
            val grayColor = ContextCompat.getColor(context, android.R.color.darker_gray)
            binding.tvTitle.setTextColor(grayColor)
            binding.tvDeskripsi.setTextColor(grayColor)

            binding.tvTitle.paintFlags =
                binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvDeskripsi.paintFlags =
                binding.tvDeskripsi.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            binding.root.setCardBackgroundColor(
                ContextCompat.getColor(
                    context,
                    R.color.light_gray_background
                )
            )

            binding.root.alpha = 0.5f

        } else {
            val blackColor = ContextCompat.getColor(context, android.R.color.black)
            binding.tvTitle.setTextColor(blackColor)
            binding.tvDeskripsi.setTextColor(
                ContextCompat.getColor(
                    context,
                    android.R.color.darker_gray
                )
            )

            binding.tvTitle.paintFlags =
                binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            binding.tvDeskripsi.paintFlags =
                binding.tvDeskripsi.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

            binding.root.setCardBackgroundColor(
                ContextCompat.getColor(
                    context,
                    android.R.color.white
                )
            )
            binding.root.alpha = 1f
        }
    }

    override fun getItemCount() = tasks.size
}