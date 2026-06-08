package hospital.model;

import java.util.HashMap;
import java.util.Map;

// =====================================================
// OOP CONCEPT: INHERITANCE + POLYMORPHISM
// =====================================================
// Nurse extends Staff (which extends Person).
// Same inheritance chain as Doctor, different specialization.

public class Nurse extends Staff {

    private String ward;   // e.g. "Ward A", "ICU"
    private String shift;  // "MORNING", "EVENING", "NIGHT"

    // CONSTRUCTOR
    public Nurse(String staffId, String name, int age, String phone,
                 String department, double salary, String ward, String shift) {
        super(staffId, name, age, phone, department, salary);
        this.ward  = ward;
        this.shift = shift;
    }

    // POLYMORPHISM: Nurse's own version of showInfo()
    @Override
    public void showInfo() {
        System.out.println("-------- NURSE INFO --------");
        System.out.println("Staff ID  : " + getStaffId());
        System.out.println("Name      : " + getName());
        System.out.println("Ward      : " + ward);
        System.out.println("Shift     : " + shift);
        System.out.println("Dept      : " + getDepartment());
        System.out.println("Phone     : " + getPhone());
        System.out.println("----------------------------");
    }

    // Nurse-specific method
    public void attendPatient(Patient patient) {
        System.out.println("Nurse " + getName() + " is attending: " + patient.getName());
    }

    // GETTERS
    public String getWard()  { return ward;  }
    public String getShift() { return shift; }

    // SETTERS
    public void setWard(String ward)   { this.ward  = ward;  }
    public void setShift(String shift) { this.shift = shift; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id",         getStaffId());
        map.put("name",       getName());
        map.put("age",        getAge());
        map.put("phone",      getPhone());
        map.put("department", getDepartment());
        map.put("salary",     getSalary());
        map.put("ward",       ward);
        map.put("shift",      shift);
        return map;
    }
}
