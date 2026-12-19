package home;

/**
 * Stores a task and validates each value before saving it.
 * TaskService enforces uniqueness of the immutable task ID.
 */
public final class Task {
    private final String taskId;
    private String name;
    private String description;

    public Task(String taskId, String name, String description) {
        validateLength(taskId, 10, "Task ID");
        this.taskId = taskId;
        setName(name);
        setDescription(description);
    }

    public String getTaskId() {
        return taskId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setName(String name) {
        validateLength(name, 20, "Name");
        this.name = name;
    }

    public void setDescription(String description) {
        validateLength(description, 50, "Description");
        this.description = description;
    }

    private static void validateLength(String value, int maximum, String field) {
        // The requirements specify non-null values and a maximum length only.
        if (value == null || value.length() > maximum) {
            throw new IllegalArgumentException(
                    field + " must not be null or longer than " + maximum + " characters.");
        }
    }
}