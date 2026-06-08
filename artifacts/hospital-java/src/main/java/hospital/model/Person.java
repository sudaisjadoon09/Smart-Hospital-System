package hospital.model;

// =====================================================
// OOP CONCEPT: ABSTRACT CLASS + ENCAPSULATION
// =====================================================
// abstract class = a class you CANNOT create objects from directly.
// It is only used as a BASE for other classes.
// Person is the parent of Patient, Doctor, Nurse.

public abstract class Person {

    // ENCAPSULATION: fields are private
    // private = only this class can access them directly
    private String name;
    private int    age;
    private String phone;

    // CONSTRUCTOR: runs when object is created
    public Person(String name, int age, String phone) {
        this.name  = name;
        this.age   = age;
        this.phone = phone;
    }

    // ABSTRACT METHOD: has no body here.
    // Every subclass (Patient, Doctor, Nurse) MUST write their own version.
    // This is ABSTRACTION — we define WHAT to do, not HOW.
    public abstract void showInfo();

    // GETTERS: public methods to read private fields (Encapsulation)
    public String getName()  { return name;  }
    public int    getAge()   { return age;   }
    public String getPhone() { return phone; }

    // SETTERS: public methods to change private fields
    public void setName(String name)   { this.name  = name;  }
    public void setAge(int age)        { this.age   = age;   }
    public void setPhone(String phone) { this.phone = phone; }
}
