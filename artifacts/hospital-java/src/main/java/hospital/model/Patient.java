package hospital.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// =====================================================
// OOP CONCEPT: INHERITANCE + POLYMORPHISM
// =====================================================
// "extends Person" means Patient INHERITS everything from Person.
// Patient gets name, age, phone for FREE — no need to rewrite them.
// Patient ADDS its own fields: id, bloodGroup, disease, status.

public class Patient extends Person {

    // Patient's OWN fields (in addition to Person's inherited fields)
    private String id;
    private String bloodGroup;
    private String disease;
    private String admissionDate;
    private String status;              // ADMITTED, DISCHARGED, OUTPATIENT
    private String assignedDoctorId;
    private String notes;
    private double billAmount;
    private ArrayList<String> medicines;  // list of prescribed medicines

    // Valid status constants
    public static final String STATUS_ADMITTED    = "ADMITTED";
    public static final String STATUS_DISCHARGED  = "DISCHARGED";
    public static final String STATUS_OUTPATIENT  = "OUTPATIENT";

    // CONSTRUCTOR
    public Patient(String id, String name, int age, String phone, String bloodGroup) {
        super(name, age, phone);   // "super()" calls Person's constructor first
        this.id             = id;
        this.bloodGroup     = bloodGroup;
        this.disease        = "Not diagnosed";
        this.admissionDate  = LocalDate.now().toString();
        this.status         = STATUS_ADMITTED;
        this.billAmount     = 0.0;
        this.medicines      = new ArrayList<>();
        this.assignedDoctorId = null;
        this.notes          = null;
    }

    // POLYMORPHISM: showInfo() is abstract in Person
    // Patient writes its OWN version — same method name, different output
    @Override
    public void showInfo() {
        System.out.println("-------- PATIENT INFO --------");
        System.out.println("ID          : " + id);
        System.out.println("Name        : " + getName());
        System.out.println("Age         : " + getAge());
        System.out.println("Phone       : " + getPhone());
        System.out.println("Blood Group : " + bloodGroup);
        System.out.println("Disease     : " + disease);
        System.out.println("Status      : " + status);
        System.out.println("Bill        : Rs. " + billAmount);
        System.out.println("------------------------------");
    }

    // Add a medicine to the list
    public void addMedicine(String medicine) {
        medicines.add(medicine);
        System.out.println("Medicine added: " + medicine);
    }

    // Add charges to the bill
    public void addCharge(double amount) {
        billAmount += amount;
    }

    public void showMedicines() {
        if (medicines.isEmpty()) {
            System.out.println("No medicines prescribed yet.");
            return;
        }
        System.out.println("Medicines for " + getName() + ":");
        for (int i = 0; i < medicines.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + medicines.get(i));
        }
    }

    // GETTERS
    public String getId()             { return id;             }
    public String getBloodGroup()     { return bloodGroup;     }
    public String getDisease()        { return disease;        }
    public String getStatus()         { return status;         }
    public String getAdmissionDate()  { return admissionDate;  }
    public String getAssignedDoctorId() { return assignedDoctorId; }
    public String getNotes()          { return notes;          }
    public double getBillAmount()     { return billAmount;     }

    // SETTERS
    public void setDisease(String disease)          { this.disease         = disease;        }
    public void setBloodGroup(String bloodGroup)    { this.bloodGroup      = bloodGroup;     }
    public void setAssignedDoctorId(String doctorId){ this.assignedDoctorId = doctorId;      }
    public void setNotes(String notes)              { this.notes           = notes;          }
    public void setStatus(String status) {
        if (status.equals(STATUS_ADMITTED) || status.equals(STATUS_DISCHARGED)
                || status.equals(STATUS_OUTPATIENT)) {
            this.status = status;
        }
    }
    public void discharge() { this.status = STATUS_DISCHARGED; }

    // Convert to Map for JSON API response
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id",               id);
        map.put("name",             getName());
        map.put("age",              getAge());
        map.put("phone",            getPhone());
        map.put("disease",          disease);
        map.put("bloodGroup",       bloodGroup);
        map.put("admissionDate",    admissionDate);
        map.put("status",           status);
        map.put("assignedDoctorId", assignedDoctorId);
        map.put("notes",            notes);
        return map;
    }
}
