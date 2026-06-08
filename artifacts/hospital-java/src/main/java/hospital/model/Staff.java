package hospital.model;

// =====================================================
// OOP CONCEPT: ABSTRACT CLASS + INHERITANCE CHAIN
// =====================================================
// Staff also extends Person — so we have a chain:
//   Person  <—  Staff  <—  Doctor
//   Person  <—  Staff  <—  Nurse
// Staff adds fields that ALL staff share: staffId, salary, department.

public abstract class Staff extends Person {

    private String staffId;
    private String department;
    private double salary;

    // CONSTRUCTOR — calls super(name, age, phone) to set Person's fields
    public Staff(String staffId, String name, int age, String phone,
                 String department, double salary) {
        super(name, age, phone);   // sets Person fields
        this.staffId    = staffId;
        this.department = department;
        this.salary     = salary;
    }

    // abstract — Doctor and Nurse must each write their own version
    public abstract void showInfo();

    // This method is shared by ALL staff — not abstract
    public void showSalary() {
        System.out.println(getName() + "'s Salary: Rs. " + salary);
    }

    // GETTERS
    public String getStaffId()    { return staffId;    }
    public String getDepartment() { return department; }
    public double getSalary()     { return salary;     }

    // SETTERS
    public void setSalary(double salary)         { this.salary     = salary;     }
    public void setDepartment(String department) { this.department = department; }
}
