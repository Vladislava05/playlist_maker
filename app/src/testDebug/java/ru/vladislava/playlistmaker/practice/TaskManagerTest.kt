package ru.kater1nart.playlistmaker.practice

import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.practice.solid.*

class TaskManagerTest {
    @Test fun addCompleteDeletePreservesOtherTasksAndNotifiesOnce() {
        val messages = mutableListOf<Task>()
        val manager = TaskManager(InMemoryTaskRepository(), CompletionNotifier { messages.add(it) })
        manager.addTask(Task(1,"Buy groceries")); manager.addTask(Task(2,"Clean the house"))
        manager.completeTask(1); manager.deleteTask(2)
        assertEquals(listOf(Task(1,"Buy groceries",true)),manager.getTasks())
        assertEquals(listOf(Task(1,"Buy groceries",true)),messages)
    }
    @Test fun missingTaskDoesNotNotify() {
        var notifications=0
        val manager=TaskManager(InMemoryTaskRepository(),CompletionNotifier { notifications++ })
        manager.completeTask(42)
        assertEquals(0,notifications)
    }
    @Test fun repositorySnapshotCannotMutateStoredTasks() {
        val repository=InMemoryTaskRepository();repository.save(Task(1,"A"))
        val snapshot=repository.all();repository.save(Task(2,"B"))
        assertEquals(listOf(Task(1,"A")),snapshot)
    }
    @Test fun anotherNotificationChannelNeedsNoManagerChanges() {
        val pushMessages=mutableListOf<String>()
        val manager=TaskManager(InMemoryTaskRepository(),CompletionNotifier { pushMessages.add(it.title) })
        manager.addTask(Task(3,"Walk"));manager.completeTask(3)
        assertEquals(listOf("Walk"),pushMessages)
    }
}
