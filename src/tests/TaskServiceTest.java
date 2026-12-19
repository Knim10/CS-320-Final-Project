package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import home.*;

/** Tests unique IDs, deletion, updates, and rejection of invalid operations. */
public class TaskServiceTest {
    private static final String MAX_NAME = "12345678901234567890";
    private static final String MAX_DESCRIPTION =
            "12345678901234567890123456789012345678901234567890";

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService();
        service.addTask(new Task("T1", "Study", "Review chapter one"));
        service.addTask(new Task("T2", "Exercise", "Walk for thirty minutes"));
    }

    @Test
    void addsTasksWithDifferentIds() {
        assertFirstTaskUnchanged();
        assertSecondTaskUnchanged();
    }

    @Test
    void duplicateIdIsRejectedWithoutReplacingExistingTask() {
        // A separate String instance must still count as the same ID.
        Task duplicate = new Task(new String("T1"), "Replacement", "Different description");
        assertThrows(IllegalArgumentException.class, () -> service.addTask(duplicate));
        assertFirstTaskUnchanged();
        assertSecondTaskUnchanged();
    }

    @Test
    void addingSameTaskTwiceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addTask(service.getTask("T1")));
        assertFirstTaskUnchanged();
    }

    @Test
    void nullTaskIsRejectedWithoutChangingExistingTasks() {
        assertThrows(IllegalArgumentException.class, () -> service.addTask(null));
        assertFirstTaskUnchanged();
        assertSecondTaskUnchanged();
    }

    @Test
    void deletesOnlyTaskWithSelectedId() {
        service.deleteTask(new String("T1"));
        assertThrows(IllegalArgumentException.class, () -> service.getTask("T1"));
        assertSecondTaskUnchanged();
    }
    
    @Test
    void deletedTaskCannotBeUpdatedOrDeletedAgain() {
        service.deleteTask("T1");
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.updateName("T1", "New name")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.updateDescription("T1", "New description")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.deleteTask("T1")));
        assertSecondTaskUnchanged();
    }

    @Test
    void deletedIdCanBeUsedAgain() {
        service.deleteTask("T1");
        service.addTask(new Task("T1", "New task", "New description"));
        assertTask(service.getTask("T1"), "T1", "New task", "New description");
        assertSecondTaskUnchanged();
    }

    @Test
    void serviceInstancesHaveIndependentStorage() {
        TaskService otherService = new TaskService();
        assertThrows(IllegalArgumentException.class, () -> otherService.getTask("T1"));
        otherService.addTask(new Task("T1", "Other task", "Other description"));
        assertFirstTaskUnchanged();
        assertTask(otherService.getTask("T1"), "T1", "Other task", "Other description");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"MISSING"})
    void operationsRejectNullOrUnknownIdWithoutChangingTasks(String id) {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.getTask(id)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.deleteTask(id)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.updateName(id, "New name")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.updateDescription(id, "New description")));
        assertFirstTaskUnchanged();
        assertSecondTaskUnchanged();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "Submit work", MAX_NAME})
    void updatesNameOnlyForSelectedId(String valid) {
        service.updateName(new String("T1"), valid);
        assertTask(service.getTask("T1"), "T1", valid, "Review chapter one");
        assertSecondTaskUnchanged();
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"", "A", "Review chapter two", MAX_DESCRIPTION})
    void updatesDescriptionOnlyForSelectedId(String valid) {
        service.updateDescription(new String("T1"), valid);
        assertTask(service.getTask("T1"), "T1", "Study", valid);
        assertSecondTaskUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_NAME + "1"})
    void rejectsInvalidNameWithoutChangingTasks(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateName("T1", invalid));
        assertFirstTaskUnchanged();
        assertSecondTaskUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_DESCRIPTION + "1"})
    void rejectsInvalidDescriptionWithoutChangingTasks(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateDescription("T1", invalid));
        assertFirstTaskUnchanged();
        assertSecondTaskUnchanged();
    }

    private void assertFirstTaskUnchanged() {
        assertTask(service.getTask("T1"), "T1", "Study", "Review chapter one");
    }

    private void assertSecondTaskUnchanged() {
        assertTask(service.getTask("T2"), "T2", "Exercise", "Walk for thirty minutes");
    }

    private static void assertTask(Task actual, String id, String name, String description) {
        assertAll(
                () -> assertEquals(id, actual.getTaskId()),
                () -> assertEquals(name, actual.getName()),
                () -> assertEquals(description, actual.getDescription()));
    }
}