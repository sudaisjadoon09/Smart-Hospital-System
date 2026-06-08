package hospital.model;

import java.util.HashMap;
import java.util.Map;

// =====================================================
// OOP CONCEPT: INHERITANCE + POLYMORPHISM
// =====================================================
// Doctor extends Staff, which extends Person.
// Inheritance chain: Person → Staff → Doctor
// Doctor ADDS: specialization, consultationFee, available.

public class Doctor extends Staff {

    private String  specialization;   // e.g. "Cardiologist", "Neurologist"
    private double  consultationFee;
    private boolean available;        // is the doctor free to take patients?

    // CONSTRUCTOR
    public Doctor(String staffId, String name, int age, String phone,
                  String department, double salary,
                  String specialization, double consultationFee) {
        super(staffId, name, age, phone, department, salary);  // Staff constructor
        this.specialization  = specialization;
        this.consultationFee = consultationFee;
        this.available       = true;   // doctor starts as available
    }

    // POLYMORPHISM: Doctor's own version of showInfo()
    // Same method name as Nurse.showInfo() — different output
    @Override
    public void showInfo() {
        System.out.println("-------- DOCTOR INFO --------");
        System.out.println("Staff ID      : " + getStaffId());
        System.out.println("Name          : Dr. " + getName());
        System.out.println("Specialization: " + specialization);
        System.out.println("Department    : " + getDepartment());
        System.out.println("Consult Fee   : Rs. " + consultationFee);
        System.out.println("Phone         : " + getPhone());
        System.out.println("Available     : " + (available ? "Yes" : "No"));
        System.out.println("-----------------------------");
    }

    // GETTERS
    public String  getSpecialization()  { return specialization;  }
    public double  getConsultationFee() { return consultationFee; }
    public boolean isAvailable()        { return available;       }

    // SETTERS
    public void setAvailable(boolean available)          { this.available     = available;     }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setConsultationFee(double fee)           { this.consultationFee = fee;          }

    // Convert to Map for JSON serialization
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id",              getStaffId());
        map.put("name",            getName());
        map.put("age",             getAge());
        map.put("phone",           getPhone());
        map.put("department",      getDepartment());
        map.put("salary",          getSalary());
        map.put("specialization",  specialization);
        map.put("consultationFee", consultationFee);
        map.put("available",       available);
        return map;
    }
}
