package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import home.*;

/** Verifies unique IDs, deletion, and preservation of unrelated appointments. */
public class AppointmentServiceTest {
    private AppointmentService service;
    private Appointment first;
    private Appointment second;
    private Date futureDate;

    @BeforeEach
    void setUp() {
        service = new AppointmentService();
        futureDate = new Date(System.currentTimeMillis() + 86_400_000L);
        first = new Appointment("A1", futureDate, "Dental checkup");
        second = new Appointment("A2", futureDate, "Eye exam");
        service.addAppointment(first);
        service.addAppointment(second);
    }

    @Test
    void addsAppointmentsWithDifferentIds() {
        assertBothAppointmentsUnchanged();
    }

    @Test
    void duplicateIdIsRejectedWithoutReplacingExistingAppointment() {
        // Equal strings must count as the same ID even when objects differ.
        Appointment duplicate = new Appointment(new String("A1"), futureDate, "Replacement");
        assertThrows(IllegalArgumentException.class, () -> service.addAppointment(duplicate));
        assertBothAppointmentsUnchanged();
    }

    @Test
    void addingSameAppointmentTwiceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.addAppointment(first));
        assertBothAppointmentsUnchanged();
    }

    @Test
    void nullAppointmentIsRejectedWithoutChangingStorage() {
        assertThrows(IllegalArgumentException.class, () -> service.addAppointment(null));
        assertBothAppointmentsUnchanged();
    }

    @Test
    void retrievesAppointmentUsingEqualIdValue() {
        assertSame(first, service.getAppointment(new String("A1")));
    }

    @Test
    void deletesOnlyAppointmentWithSelectedId() {
        service.deleteAppointment(new String("A1"));
        assertThrows(IllegalArgumentException.class, () -> service.getAppointment("A1"));
        assertSame(second, service.getAppointment("A2"));
    }

    @Test
    void deletingSameIdAgainIsRejected() {
        service.deleteAppointment("A1");
        assertThrows(IllegalArgumentException.class, () -> service.deleteAppointment("A1"));
        assertSame(second, service.getAppointment("A2"));
    }

    @Test
    void deletedIdCanBeUsedAgain() {
        service.deleteAppointment("A1");
        Appointment replacement = new Appointment("A1", futureDate, "New appointment");
        service.addAppointment(replacement);
        assertSame(replacement, service.getAppointment("A1"));
        assertSame(second, service.getAppointment("A2"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"MISSING"})
    void invalidLookupIdIsRejectedWithoutChangingStorage(String id) {
        assertThrows(IllegalArgumentException.class, () -> service.getAppointment(id));
        assertBothAppointmentsUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"MISSING"})
    void invalidDeletionIdIsRejectedWithoutChangingStorage(String id) {
        assertThrows(IllegalArgumentException.class, () -> service.deleteAppointment(id));
        assertBothAppointmentsUnchanged();
    }

    @Test
    void serviceInstancesHaveIndependentStorage() {
        AppointmentService otherService = new AppointmentService();
        assertThrows(IllegalArgumentException.class, () -> otherService.getAppointment("A1"));
        Appointment other = new Appointment("A1", futureDate, "Other service");
        otherService.addAppointment(other);
        assertSame(other, otherService.getAppointment("A1"));
        assertBothAppointmentsUnchanged();
    }

    @Test
    void deletesAllAppointmentsAndAllowsAddingAgain() {
        service.deleteAppointment("A1");
        service.deleteAppointment("A2");
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.getAppointment("A1")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getAppointment("A2")));
        service.addAppointment(first);
        assertSame(first, service.getAppointment("A1"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1234567890"})
    void acceptsBoundaryIdsAndStillEnforcesUniqueness(String id) {
        Appointment appointment = new Appointment(id, futureDate, "Boundary ID");
        service.addAppointment(appointment);
        assertSame(appointment, service.getAppointment(id));
        assertThrows(IllegalArgumentException.class,
                () -> service.addAppointment(new Appointment(id, futureDate, "Duplicate")));
        service.deleteAppointment(id);
        assertThrows(IllegalArgumentException.class, () -> service.getAppointment(id));
        assertBothAppointmentsUnchanged();
    }

    private void assertBothAppointmentsUnchanged() {
        assertAll(
                () -> assertSame(first, service.getAppointment("A1")),
                () -> assertSame(second, service.getAppointment("A2")),
                () -> assertEquals("A1", first.getAppointmentId()),
                () -> assertEquals("A2", second.getAppointmentId()),
                () -> assertEquals(futureDate, first.getAppointmentDate()),
                () -> assertEquals(futureDate, second.getAppointmentDate()),
                () -> assertEquals("Dental checkup", first.getDescription()),
                () -> assertEquals("Eye exam", second.getDescription()));
    }
}

