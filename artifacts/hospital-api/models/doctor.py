# =====================================================
# OOP CONCEPT: INHERITANCE + POLYMORPHISM
# =====================================================
# Doctor INHERITS from Staff, which inherits from Person.
# This is called a multi-level inheritance chain:
#   Person → Staff → Doctor
# Doctor adds its own fields: specialization, fee, availability.

from models.staff import Staff

class Doctor(Staff):
    """Doctor extends Staff (which extends Person)."""

    def __init__(self, doctor_id: str, name: str, age: int, phone: str,
                 department: str, salary: float,
                 specialization: str, consultation_fee: float):
        # Call Staff constructor (which calls Person constructor)
        super().__init__(doctor_id, name, age, phone, department, salary)
        self._specialization = specialization
        self._consultation_fee = consultation_fee
        self._available = True   # doctor starts as available

    # GETTERS
    def get_specialization(self) -> str:
        return self._specialization

    def get_consultation_fee(self) -> float:
        return self._consultation_fee

    def is_available(self) -> bool:
        return self._available

    # SETTERS
    def set_available(self, available: bool):
        self._available = available

    def set_specialization(self, spec: str):
        self._specialization = spec

    def set_consultation_fee(self, fee: float):
        self._consultation_fee = fee

    # POLYMORPHISM: Doctor's own version of get_info()
    def get_info(self) -> dict:
        info = super().get_info()   # get all Staff fields
        info.update({
            "id": self._staff_id,
            "specialization": self._specialization,
            "consultationFee": self._consultation_fee,
            "available": self._available
        })
        return info

    def to_dict(self) -> dict:
        """Convert to JSON-friendly dictionary for the API response."""
        return {
            "id": self._staff_id,
            "name": self._name,
            "age": self._age,
            "phone": self._phone,
            "department": self._department,
            "salary": self._salary,
            "specialization": self._specialization,
            "consultationFee": self._consultation_fee,
            "available": self._available
        }
