# =====================================================
# OOP CONCEPT: INHERITANCE
# =====================================================
# Staff INHERITS from Person.
# That means Staff gets name, age, phone for FREE
# from Person — no need to repeat that code!

from models.person import Person

class Staff(Person):
    """Staff extends Person. Adds staff-specific fields."""

    def __init__(self, staff_id: str, name: str, age: int,
                 phone: str, department: str, salary: float):
        # Call the parent (Person) constructor first
        super().__init__(name, age, phone)

        # Staff-specific attributes
        self._staff_id = staff_id
        self._department = department
        self._salary = salary

    def get_staff_id(self) -> str:
        return self._staff_id

    def get_department(self) -> str:
        return self._department

    def get_salary(self) -> float:
        return self._salary

    def set_department(self, dept: str):
        self._department = dept

    # POLYMORPHISM: Overrides Person's get_info()
    def get_info(self) -> dict:
        info = super().get_info()   # get name, age, phone from Person
        info.update({
            "staff_id": self._staff_id,
            "department": self._department,
            "salary": self._salary
        })
        return info
