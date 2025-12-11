package com.example.pmobpert8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.example.pmobpert8.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvTasks.layoutManager = LinearLayoutManager(this)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val tasks = mutableListOf<Tasks>()

                for (data in snapshot.children) {
                    val task = data.getValue(Tasks::class.java)?.copy(id = data.key)

                    task?.let {
                        val isCompletedFirebase = data.child("isCompleted").getValue(Boolean::class.java) ?: false
                        it.isCompleted = isCompletedFirebase
                        tasks.add(it)
                    }
                }

                val sortedList = tasks.sortedBy { it.isCompleted }

                if (sortedList.isEmpty()) {
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                } else {
                    binding.llEmptyState.visibility = View.GONE
                    binding.rvTasks.visibility = View.VISIBLE
                }

                binding.rvTasks.adapter = TasksAdapter(
                    sortedList,
                    tasksRef,
                    this@MainActivity
                )
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddTasks.setOnClickListener {
            val dialog = AddTaskDialog(this, tasksRef)
            dialog.show()
        }
    }
}
