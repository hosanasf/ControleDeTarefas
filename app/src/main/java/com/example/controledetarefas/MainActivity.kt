package com.example.controledetarefas

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.controledetarefas.data.AppDatabase
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.controledetarefas.TaskAdapter
import com.example.controledetarefas.data.Task

class MainActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializa o banco de dados Room
        database = AppDatabase.getDatabase(this)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewTasks)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddTask)
        val progressBar = findViewById<ProgressBar>(R.id.taskProgressBar)
        val tvProgressText = findViewById<TextView>(R.id.tvProgressText)

        // Configura o Adaptador e as ações de clique
        taskAdapter = TaskAdapter(
            onTaskCheckChanged = { task ->
                // Atualiza o status de concluído no banco de dados
                lifecycleScope.launch { database.taskDao().updateTask(task) }
            },
            onDeleteTask = { task ->
                // Remove a tarefa do banco de dados
                lifecycleScope.launch { database.taskDao().deleteTask(task) }
            },
            onEditTask = { task ->
                // Abre a tela de cadastro em modo de edição, passando os dados existentes
                val intent = Intent(this, TaskActivity::class.java)
                intent.putExtra("TASK_ID", task.id)
                intent.putExtra("TASK_TITLE", task.title)
                intent.putExtra("TASK_DESC", task.description)
                intent.putExtra("TASK_DATE", task.dueDate)
                startActivity(intent)
            }
        )

        recyclerView.adapter = taskAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Botão flutuante para abrir a tela de criação de nova tarefa
        fabAdd.setOnClickListener {
            startActivity(Intent(this, TaskActivity::class.java))
        }

        // Observa o banco de dados. Qualquer alteração atualiza a lista na hora
        lifecycleScope.launch {
            database.taskDao().getAllTasks().collectLatest { tasks ->
                taskAdapter.setTasks(tasks)
            }
        }

        // Observa a contagem de tarefas para calcular a Barra de Progresso
        lifecycleScope.launch {
            database.taskDao().getTotalTasksCount().collectLatest { total ->
                progressBar.max = if (total > 0) total else 1
                database.taskDao().getCompletedTasksCount().collectLatest { completed ->
                    progressBar.progress = completed
                    tvProgressText.text = "Progresso: $completed de $total concluídas"
                }
            }
        }
    }
}