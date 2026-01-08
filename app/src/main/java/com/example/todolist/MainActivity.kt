package com.example.todolist

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Task(var text: String, var timestamp: String, var dueDate: String)

class MainActivity : AppCompatActivity() {

    private lateinit var editTextTask: EditText
    private lateinit var buttonAdd: Button
    private lateinit var listViewTasks: ListView
    private lateinit var taskList: ArrayList<Task>
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextTask = findViewById(R.id.editTextTask)
        buttonAdd = findViewById(R.id.buttonAdd)
        listViewTasks = findViewById(R.id.listViewTasks)

        taskList = ArrayList()
        adapter = TaskAdapter()
        listViewTasks.adapter = adapter

        buttonAdd.setOnClickListener {
            val taskText = editTextTask.text.toString()
            if (taskText.isNotEmpty()) {
                showDatePicker { selectedDate ->
                    val timestamp = getCurrentTimestamp()
                    taskList.add(Task(taskText, timestamp, selectedDate))
                    adapter.notifyDataSetChanged()
                    editTextTask.text.clear()
                    Toast.makeText(this, "Task aggiunto!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Scrivi qualcosa!", Toast.LENGTH_SHORT).show()
            }
        }

        listViewTasks.setOnItemClickListener { _, _, position, _ ->
            showOptionsDialog(position)
        }
    }

    private fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALIAN)
        return sdf.format(Date())
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    "%02d/%02d/%d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                onDateSelected(formattedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.datePicker.minDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    private fun showOptionsDialog(position: Int) {
        val options = arrayOf("Modifica", "Elimina")

        AlertDialog.Builder(this)
            .setTitle("Cosa vuoi fare?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editTask(position)
                    1 -> deleteTask(position)
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun editTask(position: Int) {
        val currentTask = taskList[position]
        val editText = EditText(this)
        editText.setText(currentTask.text)

        AlertDialog.Builder(this)
            .setTitle("Modifica Task")
            .setView(editText)
            .setPositiveButton("Salva") { _, _ ->
                val newTaskText = editText.text.toString()
                if (newTaskText.isNotEmpty()) {
                    showDatePicker { selectedDate ->
                        taskList[position].text = newTaskText
                        taskList[position].timestamp = getCurrentTimestamp()
                        taskList[position].dueDate = selectedDate
                        adapter.notifyDataSetChanged()
                        Toast.makeText(this, "Task modificato!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Il task non può essere vuoto!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun deleteTask(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Elimina Task")
            .setMessage("Sei sicuro di voler eliminare questo task?")
            .setPositiveButton("Elimina") { _, _ ->
                taskList.removeAt(position)
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "Task eliminato!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    inner class TaskAdapter : ArrayAdapter<Task>(this@MainActivity, 0, taskList) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: layoutInflater.inflate(
                android.R.layout.simple_list_item_2, parent, false
            )

            val task = taskList[position]

            val text1 = view.findViewById<TextView>(android.R.id.text1)
            val text2 = view.findViewById<TextView>(android.R.id.text2)

            text1.text = task.text
            text1.textSize = 16f

            text2.text = "Creato: ${task.timestamp}\nScadenza: ${task.dueDate}"
            text2.textSize = 12f

            return view
        }
    }
}