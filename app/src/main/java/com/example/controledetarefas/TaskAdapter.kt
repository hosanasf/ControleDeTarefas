package com.example.controledetarefas

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.controledetarefas.data.Task // Se o seu pacote tiver outro nome, clique na linha vermelha e pressione Alt+Enter para corrigir

class TaskAdapter(
    private val onTaskCheckChanged: (Task) -> Unit,
    private val onDeleteTask: (Task) -> Unit,
    private val onEditTask: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private var tasks = emptyList<Task>()

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvTaskDate)
        val cbCompleted: CheckBox = itemView.findViewById(R.id.cbTaskCompleted)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        // Ficará vermelho temporariamente até criarmos o XML no passo seguinte
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val currentTask = tasks[position]
        holder.tvTitle.text = currentTask.title
        holder.tvDate.text = "Prazo: ${currentTask.dueDate}"
        holder.cbCompleted.isChecked = currentTask.isCompleted

        // Riscar o texto se a tarefa já estiver concluída
        if (currentTask.isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.cbCompleted.setOnCheckedChangeListener { _, isChecked ->
            currentTask.isCompleted = isChecked
            onTaskCheckChanged(currentTask)
        }

        holder.btnDelete.setOnClickListener { onDeleteTask(currentTask) }
        holder.itemView.setOnClickListener { onEditTask(currentTask) }
    }

    override fun getItemCount() = tasks.size

    fun setTasks(newTasks: List<Task>) {
        this.tasks = newTasks
        notifyDataSetChanged()
    }
}