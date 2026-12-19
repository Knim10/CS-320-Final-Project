package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import home.*;

/** Tests task construction, field boundaries, and validated updates. */
public class TaskTest {
    private static final String MAX_ID = "1234567890";
    private static final String MAX_NAME = "12345678901234567890";
    private static final String MAX_DESCRIPTION =
            "12345678901234567890123456789012345678901234567890";

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task("T1", "Study", "Review chapter one");
    }

    @Test
    void constructorStoresAllFields() {
        assertTask(task, "T1", "Study", "Review chapter one");
    }

    @Test
    void constructorAcceptsMaximumFieldLengths() {
        Task maximum = new Task(MAX_ID, MAX_NAME, MAX_DESCRIPTION);
        assertTask(maximum, MAX_ID, MAX_NAME, MAX_DESCRIPTION);
    }

    @Test
    void constructorAcceptsSingleCharacterFields() {
        Task shortTask = new Task("1", "A", "B");
        assertTask(shortTask, "1", "A", "B");
    }

    @Test
    void constructorAllowsEmptyStringsBecauseNoMinimumLengthIsSpecified() {
        Task emptyTask = new Task("", "", "");
        assertTask(emptyTask, "", "", "");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_ID + "1"})
    void constructorRejectsInvalidId(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Task(invalid, "Study", "Review chapter one"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_NAME + "1"})
    void constructorRejectsInvalidName(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("T1", invalid, "Review chapter one"));
    }
    
    void constructorRejectsInvalidDescription(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("T1", "Study", invalid));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "Read notes", MAX_NAME})
    void updatesNameWithoutChangingOtherFields(String valid) {
        task.setName(valid);
        assertTask(task, "T1", valid, "Review chapter one");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "Review chapter two", MAX_DESCRIPTION})
    void updatesDescriptionWithoutChangingOtherFields(String valid) {
        task.setDescription(valid);
        assertTask(task, "T1", "Study", valid);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_NAME + "1"})
    void invalidNameUpdateLeavesTaskUnchanged(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> task.setName(invalid));
        assertTask(task, "T1", "Study", "Review chapter one");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_DESCRIPTION + "1"})
    void invalidDescriptionUpdateLeavesTaskUnchanged(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> task.setDescription(invalid));
        assertTask(task, "T1", "Study", "Review chapter one");
    }

    @Test
    void idRemainsUnchangedAfterBothUpdatableFieldsChange() {
        task.setName("Submit work");
        task.setDescription("Upload the finished assignment");
        assertTask(task, "T1", "Submit work", "Upload the finished assignment");
    }

    private static void assertTask(Task actual, String id, String name, String description) {
        assertAll(
                () -> assertEquals(id, actual.getTaskId()),
                () -> assertEquals(name, actual.getName()),
                () -> assertEquals(description, actual.getDescription()));
    }
}
