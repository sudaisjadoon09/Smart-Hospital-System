# =====================================================
# OOP CONCEPT: ENCAPSULATION
# =====================================================
# Patient inherits from Person (name, age, phone).
# Patient adds medical info: disease, blood group, status.

from models.person import Person
from datetime import date

# Patient status options
STATUS_ADMITTED = "ADMITTED"
STATUS_DISCHARGED = "DISCHARGED"
STATUS_OUTPATIENT = "OUTPATIENT"

class Patient(Person):
    """Patient extends Person. Holds medical information."""

    def __init__(self, patient_id: str, name: str, age: int,
                 phone: str, disease: str, blood_group: str,
                 assigned_doctor_id: str = None, notes: str = None):
        super().__init__(name, age, phone)

        self._id = patient_id
        self._disease = disease
        self._blood_group = blood_group
        self._admission_date = str(date.today())   # auto-set today's date
        self._status = STATUS_ADMITTED              # starts as admitted
        self._assigned_doctor_id = assigned_doctor_id
        self._notes = notes

    # GETTERS
    def get_id(self) -> str:
        return self._id

    def get_disease(self) -> str:
        return self._disease

    def get_blood_group(self) -> str:
        return self._blood_group

    def get_status(self) -> str:
        return self._status

    def get_admission_date(self) -> str:
        return self._admission_date

    # SETTERS
    def set_disease(self, disease: str):
        self._disease = disease

    def set_status(self, status: str):
        if status in [STATUS_ADMITTED, STATUS_DISCHARGED, STATUS_OUTPATIENT]:
            self._status = status
        else:
            raise ValueError(f"Invalid status: {status}")

    def set_assigned_doctor(self, doctor_id: str):
        self._assigned_doctor_id = doctor_id

    def set_notes(self, notes: str):
        self._notes = notes

    # Convenience methods
    def discharge(self):
        self._status = STATUS_DISCHARGED

    def to_dict(self) -> dict:
        """Convert to JSON-friendly dictionary for the API response."""
        return {
            "id": self._id,
            "name": self._name,
            "age": self._age,
            "phone": self._phone,
            "disease": self._disease,
            "bloodGroup": self._blood_group,
            "admissionDate": self._admission_date,
            "status": self._status,
            "assignedDoctorId": self._assigned_doctor_id,
            "notes": self._notes
        }
