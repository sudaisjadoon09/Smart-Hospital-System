# =====================================================
# OOP CONCEPT: ENCAPSULATION
# =====================================================
# Bill stores financial info for a patient's hospital visit.
# It calculates the total automatically.

class Bill:
    """Represents a hospital bill for a patient."""

    def __init__(self, bill_id: str, patient_id: str, patient_name: str,
                 consultation_fee: float,
                 medicine_cost: float = 0.0,
                 other_charges: float = 0.0):
        self._id = bill_id
        self._patient_id = patient_id
        self._patient_name = patient_name
        self._consultation_fee = consultation_fee
        self._medicine_cost = medicine_cost
        self._other_charges = other_charges
        self._is_paid = False

    # Automatically calculate total — no need to store it separately!
    def get_total(self) -> float:
        return self._consultation_fee + self._medicine_cost + self._other_charges

    def pay(self):
        """Mark the bill as paid."""
        self._is_paid = True

    # GETTERS
    def get_id(self) -> str:
        return self._id

    def is_paid(self) -> bool:
        return self._is_paid

    # SETTERS
    def set_medicine_cost(self, cost: float):
        self._medicine_cost = cost

    def set_other_charges(self, charges: float):
        self._other_charges = charges

    def set_paid(self, paid: bool):
        self._is_paid = paid

    def to_dict(self) -> dict:
        """Convert to JSON-friendly dictionary for the API response."""
        return {
            "id": self._id,
            "patientId": self._patient_id,
            "patientName": self._patient_name,
            "consultationFee": self._consultation_fee,
            "medicineCost": self._medicine_cost,
            "otherCharges": self._other_charges,
            "total": self.get_total(),
            "isPaid": self._is_paid
        }
