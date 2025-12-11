package com.example.pmobpert8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.example.pmobpert8.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTaskDialog(
    private val context: Context,
    private val taskRef: DatabaseReference,
    private val taskToEdit: Tasks
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // 1. Populate fields with existing data
        dialogBinding.editTextTitleTask.setText(taskToEdit.title)
        dialogBinding.editTextDeskripsi.setText(taskToEdit.deskripsi)
        dialogBinding.editTaskDeadline.setText(taskToEdit.deadline)

        // 2. Setup DatePicker (same as AddTaskDialog)
        dialogBinding.editTaskDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            val currentDeadline = taskToEdit.deadline
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            if (!currentDeadline.isNullOrEmpty()) {
                try {
                    val date = dateFormat.parse(currentDeadline)
                    date?.let { calendar.time = it }
                } catch (e: Exception) { /* Tangani error parsing jika perlu */ }
            }


            DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    dialogBinding.editTaskDeadline.setText(dateFormat.format(selectedCalendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Edit Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val newTitle = dialogBinding.editTextTitleTask.text.toString()
                val newDeskripsi = dialogBinding.editTextDeskripsi.text.toString()
                val newDeadline = dialogBinding.editTaskDeadline.text.toString()

                if (newTitle.isEmpty() || newDeadline.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    updateDataInFirebase(newTitle, newDeskripsi, newDeadline)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updateDataInFirebase(title: String, deskripsi: String, deadline: String) {
        val updates = mapOf(
            "title" to title,
            "deskripsi" to deskripsi,
            "deadline" to deadline
        )

        taskToEdit.id?.let { id ->
            taskRef.child(id).updateChildren(updates)
                .addOnSuccessListener {
                    Toast.makeText(context, "Data berhasil diubah!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}