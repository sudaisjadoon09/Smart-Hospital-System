# =====================================================
# OOP CONCEPT: ENCAPSULATION
# =====================================================
# Appointment stores info about a patient visiting a doctor.
# Status can be: PENDING, CONFIRMED, CANCELLED

class Appointment:
    """Represents a booking between a patient and a doctor."""

    STATUS_PENDING = "PENDING"
    STATUS_CONFIRMED = "CONFIRMED"
    STATUS_CANCELLED = "CANCELLED"

    def __init__(self, appointment_id: str, patient_id: str, patient_name: str,
                 doctor_id: str, doctor_name: str,
                 date: str, time: str, reason: str):
        self._id = appointment_id
        self._patient_id = patient_id
        self._patient_name = patient_name
        self._doctor_id = doctor_id
        self._doctor_name = doctor_name
        self._date = date
        self._time = time
        self._reason = reason
        self._status = self.STATUS_PENDING   # always starts as PENDING

    # Methods to change status
    def confirm(self):
        self._status = self.STATUS_CONFIRMED

    def cancel(self):
        self._status = self.STATUS_CANCELLED

    def reschedule(self, new_date: str, new_time: str):
        self._date = new_date
        self._time = new_time
        self._status = self.STATUS_CONFIRMED

    # GETTERS
    def get_id(self) -> str:
        return self._id

    def get_status(self) -> str:
        return self._status

    def set_status(self, status: str):
        if status in [self.STATUS_PENDING, self.STATUS_CONFIRMED, self.STATUS_CANCELLED]:
            self._status = status

    def to_dict(self) -> dict:
        """Convert to JSON-friendly dictionary for the API response."""
        return {
            "id": self._id,
            "patientId": self._patient_id,
            "patientName": self._patient_name,
            "doctorId": self._doctor_id,
            "doctorName": self._doctor_name,
            "date": self._date,
            "time": self._time,
            "reason": self._reason,
            "status": self._status
        }
