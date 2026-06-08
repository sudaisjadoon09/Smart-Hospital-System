package hospital;

import hospital.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// =====================================================
// OOP CONCEPT: SINGLETON DESIGN PATTERN
// =====================================================
// Singleton = only ONE object of this class can ever exist.
// Think of it like the hospital itself — there is only ONE hospital!
// We use this to store all our data in one central place.

public class Hospital {

    // ---- SINGLETON SETUP ----
    // Step 1: Make ONE private static instance
    private static Hospital instance;

    // Step 2: Make constructor PRIVATE so no one can do: new Hospital()
    private Hospital() {
        patients     = new ArrayList<>();
        doctors      = new ArrayList<>();
        nurses       = new ArrayList<>();
        appointments = new ArrayList<>();
        records      = new ArrayList<>();
        bills        = new ArrayList<>();
        activityLog  = new ArrayList<>();
        loadSampleData();
        System.out.println("Hospital System Started!");
    }

    // Step 3: One public method to get the single instance
    // synchronized = thread-safe (important for web servers with multiple requests)
    public static synchronized Hospital getInstance() {
        if (instance == null) {
            instance = new Hospital();   // created only once!
        }
        return instance;
    }
    // ---- END SINGLETON ----

    // ---- DATA STORAGE ----
    private ArrayList<Patient>       patients;
    private ArrayList<Doctor>        doctors;
    private ArrayList<Nurse>         nurses;
    private ArrayList<Appointment>   appointments;
    private ArrayList<MedicalRecord> records;
    private ArrayList<Bill>          bills;
    private ArrayList<Map<String,Object>> activityLog;

    // Counters to auto-generate IDs
    private int patientCount     = 1;
    private int doctorCount      = 1;
    private int nurseCount       = 1;
    private int appointmentCount = 1;
    private int recordCount      = 1;
    private int billCount        = 1;

    // ---- ID GENERATORS ----
    public String newPatientId()     { return "P-" + String.format("%03d", patientCount++);     }
    public String newDoctorId()      { return "D-" + String.format("%03d", doctorCount++);      }
    public String newNurseId()       { return "N-" + String.format("%03d", nurseCount++);       }
    public String newAppointmentId() { return "A-" + String.format("%03d", appointmentCount++); }
    public String newRecordId()      { return "R-" + String.format("%03d", recordCount++);      }
    public String newBillId()        { return "B-" + String.format("%03d", billCount++);        }

    // ---- ACTIVITY LOG ----
    private void logActivity(String type, String description) {
        Map<String, Object> entry = new HashMap<>();
        entry.put("id",          UUID.randomUUID().toString());
        entry.put("type",        type);
        entry.put("description", description);
        entry.put("timestamp",   LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        activityLog.add(0, entry);  // add to front (most recent first)
        if (activityLog.size() > 50) activityLog.remove(activityLog.size() - 1);
    }

    // =====================
    //  PATIENT METHODS
    // =====================
    public void addPatient(Patient p) {
        patients.add(p);
        logActivity("PATIENT_REGISTERED", "Patient " + p.getName() + " registered");
    }

    public Patient findPatient(String id) {
        for (Patient p : patients) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    public List<Patient> getAllPatients(String search, String disease) {
        List<Patient> result = new ArrayList<>(patients);
        if (search != null && !search.isBlank()) {
            String s = search.toLowerCase();
            result.removeIf(p -> !p.getName().toLowerCase().contains(s)
                               && !p.getId().toLowerCase().contains(s));
        }
        if (disease != null && !disease.isBlank()) {
            String d = disease.toLowerCase();
            result.removeIf(p -> !p.getDisease().toLowerCase().contains(d));
        }
        return result;
    }

    public boolean deletePatient(String id) {
        return patients.removeIf(p -> p.getId().equals(id));
    }

    public void showAllPatients() {
        if (patients.isEmpty()) { System.out.println("No patients registered."); return; }
        System.out.println("\n===== ALL PATIENTS (" + patients.size() + ") =====");
        for (Patient p : patients) {
            System.out.println("  " + p.getId() + " | " + p.getName()
                    + " | Age: " + p.getAge() + " | " + p.getDisease());
        }
    }

    // =====================
    //  DOCTOR METHODS
    // =====================
    public void addDoctor(Doctor d) {
        doctors.add(d);
        logActivity("PATIENT_REGISTERED", "Dr. " + d.getName() + " added to staff");
    }

    public Doctor findDoctor(String id) {
        for (Doctor d : doctors) {
            if (d.getStaffId().equals(id)) return d;
        }
        return null;
    }

    public List<Doctor> getAllDoctors(String specialization, Boolean available) {
        List<Doctor> result = new ArrayList<>(doctors);
        if (specialization != null && !specialization.isBlank()) {
            String s = specialization.toLowerCase();
            result.removeIf(d -> !d.getSpecialization().toLowerCase().contains(s));
        }
        if (available != null) {
            result.removeIf(d -> d.isAvailable() != available);
        }
        return result;
    }

    public boolean deleteDoctor(String id) {
        return doctors.removeIf(d -> d.getStaffId().equals(id));
    }

    public void showAllDoctors() {
        if (doctors.isEmpty()) { System.out.println("No doctors registered."); return; }
        System.out.println("\n===== ALL DOCTORS (" + doctors.size() + ") =====");
        for (Doctor d : doctors) {
            System.out.println("  " + d.getStaffId() + " | Dr. " + d.getName()
                    + " | " + d.getSpecialization()
                    + " | Fee: Rs." + d.getConsultationFee()
                    + " | " + (d.isAvailable() ? "Available" : "Busy"));
        }
    }

    // =====================
    //  NURSE METHODS
    // =====================
    public void addNurse(Nurse n)  { nurses.add(n); }
    public List<Nurse> getAllNurses() { return new ArrayList<>(nurses); }

    public void showAllNurses() {
        if (nurses.isEmpty()) { System.out.println("No nurses registered."); return; }
        System.out.println("\n===== ALL NURSES (" + nurses.size() + ") =====");
        for (Nurse n : nurses) {
            System.out.println("  " + n.getStaffId() + " | " + n.getName()
                    + " | Ward: " + n.getWard() + " | Shift: " + n.getShift());
        }
    }

    // ========================
    //  APPOINTMENT METHODS
    // ========================
    public void addAppointment(Appointment a) {
        appointments.add(a);
        logActivity("APPOINTMENT_BOOKED",
                "Appointment booked: " + a.getPatientName() + " with Dr. " + a.getDoctorName());
    }

    public Appointment findAppointment(String id) {
        for (Appointment a : appointments) {
            if (a.getAppointmentId().equals(id)) return a;
        }
        return null;
    }

    public List<Appointment> getAllAppointments(String status, String patientId, String doctorId) {
        List<Appointment> result = new ArrayList<>(appointments);
        if (status    != null) result.removeIf(a -> !a.getStatus().equals(status));
        if (patientId != null) result.removeIf(a -> !a.getPatientId().equals(patientId));
        if (doctorId  != null) result.removeIf(a -> !a.getDoctorId().equals(doctorId));
        return result;
    }

    public boolean deleteAppointment(String id) {
        return appointments.removeIf(a -> a.getAppointmentId().equals(id));
    }

    public void showAllAppointments() {
        if (appointments.isEmpty()) { System.out.println("No appointments."); return; }
        System.out.println("\n===== ALL APPOINTMENTS (" + appointments.size() + ") =====");
        for (Appointment a : appointments) {
            System.out.println("  " + a.getAppointmentId() + " | " + a.getPatientName()
                    + " -> Dr." + a.getDoctorName()
                    + " | " + a.getDate() + " | " + a.getStatus());
        }
    }

    // ==========================
    //  MEDICAL RECORD METHODS
    // ==========================
    public void addRecord(MedicalRecord r) { records.add(r); }
    public List<MedicalRecord> getAllRecords()  { return new ArrayList<>(records); }

    public List<MedicalRecord> getRecordsByPatient(String patientId) {
        List<MedicalRecord> result = new ArrayList<>();
        for (MedicalRecord r : records) {
            if (r.getPatientId().equals(patientId)) result.add(r);
        }
        return result;
    }

    public void showRecordsByPatient(String patientName) {
        boolean found = false;
        System.out.println("\n===== RECORDS FOR: " + patientName + " =====");
        for (MedicalRecord r : records) {
            if (r.getPatientName().equalsIgnoreCase(patientName)) {
                r.showInfo(); found = true;
            }
        }
        if (!found) System.out.println("No records found.");
    }

    // =====================
    //  BILL METHODS
    // =====================
    public void addBill(Bill b) { bills.add(b); }

    public Bill findBill(String billId) {
        for (Bill b : bills) {
            if (b.getBillId().equals(billId)) return b;
        }
        return null;
    }

    public List<Bill> getAllBills(String patientId, Boolean isPaid) {
        List<Bill> result = new ArrayList<>(bills);
        if (patientId != null) result.removeIf(b -> !b.getPatientId().equals(patientId));
        if (isPaid    != null) result.removeIf(b -> b.isPaid() != isPaid);
        return result;
    }

    public void showAllBills() {
        if (bills.isEmpty()) { System.out.println("No bills."); return; }
        System.out.println("\n===== ALL BILLS (" + bills.size() + ") =====");
        for (Bill b : bills) {
            System.out.println("  " + b.getBillId() + " | " + (b.isPaid() ? "PAID" : "UNPAID"));
        }
    }

    // =====================
    //  DASHBOARD
    // =====================
    public void showDashboard() {
        System.out.println("\n========== HOSPITAL DASHBOARD ==========");
        System.out.println("  Total Patients     : " + patients.size());
        System.out.println("  Total Doctors      : " + doctors.size());
        System.out.println("  Total Nurses       : " + nurses.size());
        System.out.println("  Total Appointments : " + appointments.size());
        System.out.println("  Total Records      : " + records.size());
        System.out.println("  Total Bills        : " + bills.size());
        System.out.println("=========================================");
    }

    public Map<String, Object> getDashboardSummary() {
        // Count patients by status
        Map<String, Integer> patientsByStatus = new HashMap<>();
        for (Patient p : patients) {
            patientsByStatus.merge(p.getStatus(), 1, Integer::sum);
        }

        // Count appointments by status
        Map<String, Integer> apptByStatus = new HashMap<>();
        int pending = 0;
        for (Appointment a : appointments) {
            apptByStatus.merge(a.getStatus(), 1, Integer::sum);
            if (a.getStatus().equals(Appointment.STATUS_PENDING)) pending++;
        }

        // Total revenue from paid bills
        double revenue = 0;
        int unpaid = 0;
        for (Bill b : bills) {
            if (b.isPaid()) revenue += b.getTotal();
            else unpaid++;
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalPatients",         patients.size());
        summary.put("totalDoctors",          doctors.size());
        summary.put("totalAppointments",     appointments.size());
        summary.put("pendingAppointments",   pending);
        summary.put("unpaidBills",           unpaid);
        summary.put("totalRevenue",          revenue);
        summary.put("patientsByStatus",      patientsByStatus);
        summary.put("appointmentsByStatus",  apptByStatus);
        return summary;
    }

    public List<Map<String, Object>> getRecentActivity() {
        return new ArrayList<>(activityLog);
    }

    // =====================
    //  SAMPLE DATA
    // =====================
    private void loadSampleData() {
        LocalDate today = LocalDate.now();

        // Add sample doctors
        Doctor d1 = new Doctor("D-001", "Ahmed Khan",    45, "0301-1234567", "Cardiology",      37500, "Cardiologist",       2500);
        Doctor d2 = new Doctor("D-002", "Sara Ali",      38, "0312-2345678", "Neurology",       45000, "Neurologist",        3000);
        Doctor d3 = new Doctor("D-003", "Tariq Mehmood", 50, "0323-3456789", "Orthopedics",     42000, "Orthopedic Surgeon", 2800);
        Doctor d4 = new Doctor("D-004", "Ayesha Raza",   35, "0334-4567890", "General Medicine",22500, "General Physician",  1500);
        Doctor d5 = new Doctor("D-005", "Bilal Hussain", 42, "0345-5678901", "Pediatrics",      30000, "Pediatrician",       2000);
        doctors.add(d1); doctors.add(d2); doctors.add(d3); doctors.add(d4); doctors.add(d5);

        // Add sample nurses
        Nurse n1 = new Nurse("N-001", "Ayesha Khan", 30, "0333-1112222", "General Ward", 60000, "Ward A", "MORNING");
        nurses.add(n1);

        // Add sample patients
        Patient p1 = new Patient("P-001", "Ali Hassan",    45, "0321-9876543", "B+");
        p1.setDisease("Hypertension"); p1.setStatus(Patient.STATUS_ADMITTED);   p1.setAssignedDoctorId("D-001");
        Patient p2 = new Patient("P-002", "Fatima Malik",  32, "0332-8765432", "A+");
        p2.setDisease("Diabetes Type 2"); p2.setStatus(Patient.STATUS_OUTPATIENT); p2.setAssignedDoctorId("D-004");
        Patient p3 = new Patient("P-003", "Usman Sheikh",  28, "0343-7654321", "O+");
        p3.setDisease("Fractured Arm"); p3.setStatus(Patient.STATUS_ADMITTED);   p3.setAssignedDoctorId("D-003");
        Patient p4 = new Patient("P-004", "Zara Qureshi",  55, "0354-6543210", "AB-");
        p4.setDisease("Cardiac Arrhythmia"); p4.setStatus(Patient.STATUS_ADMITTED); p4.setAssignedDoctorId("D-001");
        Patient p5 = new Patient("P-005", "Hamza Iqbal",    8, "0365-5432109", "A-");
        p5.setDisease("Fever & Flu"); p5.setStatus(Patient.STATUS_DISCHARGED); p5.setAssignedDoctorId("D-005");
        patients.add(p1); patients.add(p2); patients.add(p3); patients.add(p4); patients.add(p5);

        // Log patient registrations
        for (Patient p : patients) {
            logActivity("PATIENT_REGISTERED", "Patient " + p.getName() + " registered");
        }

        // Add sample appointments
        String[] statuses = { "CONFIRMED", "PENDING", "CONFIRMED", "PENDING", "CONFIRMED" };
        Patient[] pts     = { p1, p2, p3, p4, p5 };
        Doctor[]  drs     = { d1, d4, d3, d1, d5 };
        String[]  reasons = { "Routine Checkup", "Blood Sugar Monitoring",
                               "Fracture Follow-up", "ECG Review", "Vaccination" };

        for (int i = 0; i < 5; i++) {
            String aid  = "A-" + String.format("%03d", appointmentCount++);
            String date = today.plusDays(i % 3 + 1).toString();
            Appointment a = new Appointment(aid, pts[i].getId(), pts[i].getName(),
                    drs[i].getStaffId(), drs[i].getName(), date, "10:00 AM", reasons[i]);
            a.setStatus(statuses[i]);
            appointments.add(a);
            logActivity("APPOINTMENT_BOOKED",
                    "Appointment booked: " + pts[i].getName() + " with Dr. " + drs[i].getName());
        }

        // Add sample bills
        Patient[] bPts = { p1, p2, p3, p4 };
        double[]  fees = { 2500, 1500, 2800, 2500 };
        double[]  meds = {  500, 1200,  800,  300 };
        double[]  othr = {  200,  500, 1500,    0 };
        for (int i = 0; i < 4; i++) {
            String bid = "B-" + String.format("%03d", billCount++);
            Bill b = new Bill(bid, bPts[i].getId(), bPts[i].getName(), fees[i], meds[i], othr[i]);
            if (i % 2 == 0) {
                b.pay();
                logActivity("BILL_PAID", "Bill paid for " + bPts[i].getName());
            }
            bills.add(b);
        }
    }
}
