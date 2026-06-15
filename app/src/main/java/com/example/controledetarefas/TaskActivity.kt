package com.example.controledetarefas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.controledetarefas.data.AppDatabase
import com.example.controledetarefas.data.Task
import kotlinx.coroutines.launch

class TaskActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private var taskIdToEdit: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task)

        database = AppDatabase.getDatabase(this)

        val etTitle = findViewById<EditText>(R.id.etTaskTitle)
        val etDescription = findViewById<EditText>(R.id.etTaskDescription)
        val etDueDate = findViewById<EditText>(R.id.etTaskDueDate)
        val btnSave = findViewById<Button>(R.id.btnSaveTask)

        // Verifica se a MainActivity enviou dados (modo Edição)
        if (intent.hasExtra("TASK_ID")) {
            taskIdToEdit = intent.getIntExtra("TASK_ID", 0)
            etTitle.setText(intent.getStringExtra("TASK_TITLE"))
            etDescription.setText(intent.getStringExtra("TASK_DESC"))
            etDueDate.setText(intent.getStringExtra("TASK_DATE"))
            btnSave.text = "Atualizar Tarefa"
        }

        // Clique do botão Salvar
        btnSave.setOnClickListener {
            val title = etTitle.text.toString()
            val desc = etDescription.text.toString()
            val date = etDueDate.text.toString()

            if (title.isBlank()) {
                Toast.makeText(this, "O título é obrigatório", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val task = Task(
                id = taskIdToEdit ?: 0,
                title = title,
                description = desc,
                dueDate = date,
                isCompleted = false
            )

            lifecycleScope.launch {
                if (taskIdToEdit == null) {
                    database.taskDao().insertTask(task)
                } else {
                    database.taskDao().updateTask(task)
                }
                finish() // Fecha a tela e volta para a MainActivity
            }
        }
    }
}