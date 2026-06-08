package hospital.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// =====================================================
// OOP CONCEPT: ENCAPSULATION
// =====================================================
// MedicalRecord stores the history of a patient's visit:
// diagnosis, treatment, medicines, and the attending doctor.

public class MedicalRecord {

    private String recordId;
    private String patientId;
    private String patientName;
    private String doctorId;
    private String doctorName;
    private String diagnosis;
    private String treatment;
    private String medicines;
    private String date;
    private String notes;

    // CONSTRUCTOR
    public MedicalRecord(String recordId, String patientId, String patientName,
                          String doctorId, String doctorName,
                          String diagnosis, String treatment, String medicines) {
        this.recordId    = recordId;
        this.patientId   = patientId;
        this.patientName = patientName;
        this.doctorId    = doctorId;
        this.doctorName  = doctorName;
        this.diagnosis   = diagnosis;
        this.treatment   = treatment;
        this.medicines   = medicines;
        this.date        = LocalDate.now().toString();
        this.notes       = "";
    }

    public void showInfo() {
        System.out.println("------ MEDICAL RECORD ------");
        System.out.println("Record ID  : " + recordId);
        System.out.println("Patient    : " + patientName);
        System.out.println("Doctor     : Dr. " + doctorName);
        System.out.println("Date       : " + date);
        System.out.println("Diagnosis  : " + diagnosis);
        System.out.println("Treatment  : " + treatment);
        System.out.println("Medicines  : " + medicines);
        System.out.println("----------------------------");
    }

    // GETTERS
    public String getRecordId()    { return recordId;    }
    public String getPatientId()   { return patientId;   }
    public String getPatientName() { return patientName; }
    public String getDoctorName()  { return doctorName;  }
    public String getDiagnosis()   { return diagnosis;   }
    public String getDate()        { return date;        }

    // SETTER
    public void setNotes(String notes) { this.notes = notes; }

    // Convert to Map for JSON API response
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id",          recordId);
        map.put("patientId",   patientId);
        map.put("patientName", patientName);
        map.put("doctorId",    doctorId);
        map.put("doctorName",  doctorName);
        map.put("diagnosis",   diagnosis);
        map.put("treatment",   treatment);
        map.put("medicines",   medicines);
        map.put("date",        date);
        map.put("notes",       notes);
        return map;
    }
}
