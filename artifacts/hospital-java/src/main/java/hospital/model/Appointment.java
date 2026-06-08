package hospital.model;

import java.util.HashMap;
import java.util.Map;

// =====================================================
// OOP CONCEPT: ENCAPSULATION
// =====================================================
// Appointment stores info about a patient visiting a doctor.
// Status can be: PENDING, CONFIRMED, CANCELLED

public class Appointment {

    private String appointmentId;
    private String patientId;
    private String patientName;
    private String doctorId;
    private String doctorName;
    private String date;
    private String time;
    private String status;
    private String reason;

    // Status constants
    public static final String STATUS_PENDING   = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // CONSTRUCTOR
    public Appointment(String appointmentId, String patientId, String patientName,
                       String doctorId, String doctorName,
                       String date, String time, String reason) {
        this.appointmentId = appointmentId;
        this.patientId     = patientId;
        this.patientName   = patientName;
        this.doctorId      = doctorId;
        this.doctorName    = doctorName;
        this.date          = date;
        this.time          = time;
        this.reason        = reason;
        this.status        = STATUS_PENDING;  // every new appointment starts as PENDING
    }

    // Methods to change status
    public void confirm()  { status = STATUS_CONFIRMED; }
    public void cancel()   { status = STATUS_CANCELLED; }

    public void reschedule(String newDate, String newTime) {
        this.date   = newDate;
        this.time   = newTime;
        this.status = STATUS_CONFIRMED;
    }

    // GETTERS
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId()     { return patientId;     }
    public String getPatientName()   { return patientName;   }
    public String getDoctorId()      { return doctorId;      }
    public String getDoctorName()    { return doctorName;    }
    public String getDate()          { return date;          }
    public String getTime()          { return time;          }
    public String getReason()        { return reason;        }
    public String getStatus()        { return status;        }

    // SETTER
    public void setStatus(String status) { this.status = status; }
    public void setDate(String date)     { this.date   = date;   }
    public void setTime(String time)     { this.time   = time;   }

    // Convert to Map for JSON API response
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id",          appointmentId);
        map.put("patientId",   patientId);
        map.put("patientName", patientName);
        map.put("doctorId",    doctorId);
        map.put("doctorName",  doctorName);
        map.put("date",        date);
        map.put("time",        time);
        map.put("reason",      reason);
        map.put("status",      status);
        return map;
    }
}
