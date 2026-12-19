package home;

import java.util.Date;

/**
 * An appointment with a fixed ID, date, and description.
 * AppointmentService enforces ID uniqueness among stored appointments.
 */
public final class Appointment {
    private final String appointmentId;
    private final Date appointmentDate;
    private final String description;

    public Appointment(String appointmentId, Date appointmentDate, String description) {
        if (appointmentId == null || appointmentId.length() > 10) {
            throw new IllegalArgumentException("Appointment ID must not be null or exceed 10 characters.");
        }
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date must not be null.");
        }

        // Copy before validation so the stored value is the value checked.
        Date dateCopy = new Date(appointmentDate.getTime());
        if (dateCopy.before(new Date())) {
            throw new IllegalArgumentException("Appointment date must not be in the past.");
        }
        if (description == null || description.length() > 50) {
            throw new IllegalArgumentException("Description must not be null or exceed 50 characters.");
        }

        this.appointmentId = appointmentId;
        this.appointmentDate = dateCopy;
        this.description = description;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public Date getAppointmentDate() {
        // Date is mutable; returning a copy protects the stored appointment.
        return new Date(appointmentDate.getTime());
    }

    public String getDescription() {
        return description;
    }
}
