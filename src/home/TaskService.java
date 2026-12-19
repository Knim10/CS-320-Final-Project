package home;

import java.util.HashMap;
import java.util.Map;

/**
 * Adds, retrieves, updates, and deletes tasks in memory by task ID.
 * Null tasks, duplicate IDs, and null or missing lookup IDs are rejected
 * with IllegalArgumentException.
 */
public class TaskService {
    private final Map<String, Task> tasks = new HashMap<>();

    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task must not be null.");
        }
        if (tasks.containsKey(task.getTaskId())) {
            throw new IllegalArgumentException("Task ID already exists.");
        }
        tasks.put(task.getTaskId(), task);
    }

    public void deleteTask(String taskId) {
        getTask(taskId); // Validate the ID before changing the collection.
        tasks.remove(taskId);
    }

    public void updateName(String taskId, String name) {
        getTask(taskId).setName(name);
    }

    public void updateDescription(String taskId, String description) {
        getTask(taskId).setDescription(description);
    }

    /** Returns the task for an existing ID; rejects null or missing IDs. */
    public Task getTask(String taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("Task ID must not be null.");
        }
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task ID was not found.");
        }
        return task;
    }
}