package home;

import java.util.HashMap;
import java.util.Map;

/** Stores appointments in memory and supports adding and deleting by ID. */
public class AppointmentService {
    private final Map<String, Appointment> appointments = new HashMap<>();

    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment must not be null.");
        }
        if (appointments.containsKey(appointment.getAppointmentId())) {
            throw new IllegalArgumentException("Appointment ID already exists.");
        }
        appointments.put(appointment.getAppointmentId(), appointment);
    }

    public void deleteAppointment(String appointmentId) {
        getAppointment(appointmentId); // Validate before changing the collection.
        appointments.remove(appointmentId);
    }

    /** Retrieves an existing appointment; rejects null or unknown IDs. */
    public Appointment getAppointment(String appointmentId) {
        if (appointmentId == null) {
            throw new IllegalArgumentException("Appointment ID must not be null.");
        }
        Appointment appointment = appointments.get(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment ID was not found.");
        }
        return appointment;
    }
}
