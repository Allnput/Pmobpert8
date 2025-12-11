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

class AddTaskDialog(
    private val context: Context,
    private val Taskref: DatabaseReference
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        dialogBinding.editTaskDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)

                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    dialogBinding.editTaskDeadline.setText(
                        dateFormat.format(selectedCalendar.time)
                    )
                },
                year, month, day
            )

            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000

            datePickerDialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->

                val title = dialogBinding.editTextTitleTask.text.toString()
                val deskripsi = dialogBinding.editTextDeskripsi.text.toString()
                val deadline = dialogBinding.editTaskDeadline.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    saveDataToFirebase(title, deskripsi, deadline)
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveDataToFirebase(title: String, deskripsi: String, deadline: String) {
        val id = Taskref.push().key
        if (id == null) {
            Toast.makeText(context, "Data gagal ditambahkan!", Toast.LENGTH_SHORT).show()
            return
        }

        val newTask = Tasks(
            id = id,
            title = title,
            deskripsi = deskripsi,
            deadline = deadline,
            isCompleted = false
        )

        Taskref.child(id).setValue(newTask)
            .addOnSuccessListener {
                Toast.makeText(context, "Data berhasil ditambah!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
    }
}
