package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import home.*;

/** Checks required fields, boundaries, and protection from mutable Date values. */
public class AppointmentTest {
    private static final String MAX_DESCRIPTION =
            "12345678901234567890123456789012345678901234567890";
    private Date futureDate;

    @BeforeEach
    void setUp() {
        // Use a generous future offset rather than a timing-sensitive current date.
        futureDate = new Date(System.currentTimeMillis() + 86_400_000L);
    }

    @Test
    void constructorStoresAllFields() {
        Appointment appointment = new Appointment("A1", futureDate, "Dental checkup");
        assertAll(
                () -> assertEquals("A1", appointment.getAppointmentId()),
                () -> assertEquals(futureDate, appointment.getAppointmentDate()),
                () -> assertEquals("Dental checkup", appointment.getDescription()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "1234567890"})
    void acceptsIdLengthsWithinMaximum(String id) {
        // The requirements specify no minimum string length.
        Appointment appointment = new Appointment(id, futureDate, "Checkup");
        assertEquals(id, appointment.getAppointmentId());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void rejectsNullOrOverlengthId(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(invalid, futureDate, "Checkup"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", MAX_DESCRIPTION})
    void acceptsDescriptionLengthsWithinMaximum(String description) {
        Appointment appointment = new Appointment("A1", futureDate, description);
        assertEquals(description, appointment.getDescription());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {MAX_DESCRIPTION + "1"})
    void rejectsNullOrOverlengthDescription(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", futureDate, invalid));
    }

    @Test
    void rejectsNullDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", null, "Checkup"));
    }

    @ParameterizedTest
    @ValueSource(longs = {60_000L, 86_400_000L, 31_536_000_000L})
    void rejectsPastDates(long millisecondsAgo) {
        Date pastDate = new Date(System.currentTimeMillis() - millisecondsAgo);
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", pastDate, "Checkup"));
    }

    @ParameterizedTest
    @ValueSource(longs = {86_400_000L, 31_536_000_000L})
    void acceptsFutureDates(long millisecondsAhead) {
        Date date = new Date(System.currentTimeMillis() + millisecondsAhead);
        Appointment appointment = new Appointment("A1", date, "Checkup");
        assertEquals(date, appointment.getAppointmentDate());
    }

    @Test
    void changingConstructorDateDoesNotChangeAppointment() {
        long expectedTime = futureDate.getTime();
        Appointment appointment = new Appointment("A1", futureDate, "Checkup");
        futureDate.setTime(0L);
        assertEquals(expectedTime, appointment.getAppointmentDate().getTime());
    }

    @Test
    void changingReturnedDateDoesNotChangeAppointment() {
        Appointment appointment = new Appointment("A1", futureDate, "Checkup");
        Date returnedDate = appointment.getAppointmentDate();
        returnedDate.setTime(0L);
        assertAll(
                () -> assertEquals(futureDate, appointment.getAppointmentDate()),
                () -> assertEquals("A1", appointment.getAppointmentId()),
                () -> assertEquals("Checkup", appointment.getDescription()));
    }
}
