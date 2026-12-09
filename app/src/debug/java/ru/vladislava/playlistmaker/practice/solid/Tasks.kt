package ru.kater1nart.playlistmaker.practice.solid

data class Task(val id: Int, val title: String, val isCompleted: Boolean = false)
interface TaskRepository {
    fun save(task: Task)
    fun find(id: Int): Task?
    fun delete(id: Int)
    fun all(): List<Task>
}
fun interface CompletionNotifier { fun notifyCompleted(task: Task) }
class InMemoryTaskRepository : TaskRepository {
    private val tasks = linkedMapOf<Int, Task>()
    override fun save(task: Task) { tasks[task.id] = task }
    override fun find(id: Int) = tasks[id]
    override fun delete(id: Int) { tasks.remove(id) }
    override fun all(): List<Task> = tasks.values.toList()
}
class TaskManager(private val repository: TaskRepository, private val notifier: CompletionNotifier) {
    fun addTask(task: Task) { repository.save(task) }
    fun completeTask(id: Int) { val task = repository.find(id) ?: return
        val completed = task.copy(isCompleted = true)
        repository.save(completed)
        notifier.notifyCompleted(completed) }
    fun deleteTask(id: Int) { repository.delete(id) }
    fun getTasks(): List<Task> = repository.all()
}
