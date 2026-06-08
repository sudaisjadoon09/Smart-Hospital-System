# =====================================================
# OOP CONCEPT: SINGLETON DESIGN PATTERN
# =====================================================
# Singleton = only ONE object of this class can ever exist.
# Think of it like the hospital itself — there is only ONE hospital!
# We use this to store all our data in one central place.
#
# In Python, we implement Singleton using a class variable _instance.

from models.patient import Patient
from models.doctor import Doctor
from models.appointment import Appointment
from models.bill import Bill
from datetime import date, timedelta
import uuid

class Hospital:
    """
    The central Hospital data store.
    Implements the Singleton pattern — only one hospital object exists.
    """

    # Step 1: Class-level variable to hold the single instance
    _instance = None

    # Step 2: __new__ controls object creation
    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._initialized = False
        return cls._instance

    def __init__(self):
        # Only initialize once, even if __init__ is called again
        if self._initialized:
            return
        self._initialized = True

        # In-memory data storage (lists/dictionaries)
        self._patients: list[Patient] = []
        self._doctors: list[Doctor] = []
        self._appointments: list[Appointment] = []
        self._bills: list[Bill] = []
        self._activity_log: list[dict] = []

        # Auto-increment counters for readable IDs
        self._patient_count = 1
        self._doctor_count = 1
        self._appointment_count = 1
        self._bill_count = 1

        # Load some realistic sample data so the app isn't empty
        self._load_sample_data()

    # Step 3: One public method to get the single instance
    @classmethod
    def get_instance(cls) -> "Hospital":
        return cls()

    # ── ID GENERATORS ──────────────────────────────────────────────────────────
    def new_patient_id(self) -> str:
        pid = f"P-{self._patient_count:03d}"
        self._patient_count += 1
        return pid

    def new_doctor_id(self) -> str:
        did = f"D-{self._doctor_count:03d}"
        self._doctor_count += 1
        return did

    def new_appointment_id(self) -> str:
        aid = f"A-{self._appointment_count:03d}"
        self._appointment_count += 1
        return aid

    def new_bill_id(self) -> str:
        bid = f"B-{self._bill_count:03d}"
        self._bill_count += 1
        return bid

    # ── ACTIVITY LOG ───────────────────────────────────────────────────────────
    def _log_activity(self, activity_type: str, description: str):
        from datetime import datetime
        self._activity_log.append({
            "id": str(uuid.uuid4()),
            "type": activity_type,
            "description": description,
            "timestamp": datetime.now().isoformat()
        })
        # Keep only the last 50 activities
        if len(self._activity_log) > 50:
            self._activity_log = self._activity_log[-50:]

    # ── PATIENT METHODS ────────────────────────────────────────────────────────
    def add_patient(self, patient: Patient) -> Patient:
        self._patients.append(patient)
        self._log_activity("PATIENT_REGISTERED", f"Patient {patient.get_name()} registered")
        return patient

    def get_all_patients(self, search: str = None, disease: str = None) -> list[Patient]:
        results = self._patients
        if search:
            s = search.lower()
            results = [p for p in results if s in p.get_name().lower() or s in p.get_id().lower()]
        if disease:
            results = [p for p in results if disease.lower() in p.get_disease().lower()]
        return results

    def find_patient(self, patient_id: str) -> Patient | None:
        for p in self._patients:
            if p.get_id() == patient_id:
                return p
        return None

    def delete_patient(self, patient_id: str) -> bool:
        for i, p in enumerate(self._patients):
            if p.get_id() == patient_id:
                self._patients.pop(i)
                return True
        return False

    # ── DOCTOR METHODS ────────────────────────────────────────────────────────
    def add_doctor(self, doctor: Doctor) -> Doctor:
        self._doctors.append(doctor)
        self._log_activity("PATIENT_REGISTERED", f"Dr. {doctor.get_name()} added to staff")
        return doctor

    def get_all_doctors(self, specialization: str = None, available: bool = None) -> list[Doctor]:
        results = self._doctors
        if specialization:
            results = [d for d in results if specialization.lower() in d.get_specialization().lower()]
        if available is not None:
            results = [d for d in results if d.is_available() == available]
        return results

    def find_doctor(self, doctor_id: str) -> Doctor | None:
        for d in self._doctors:
            if d.get_staff_id() == doctor_id:
                return d
        return None

    def delete_doctor(self, doctor_id: str) -> bool:
        for i, d in enumerate(self._doctors):
            if d.get_staff_id() == doctor_id:
                self._doctors.pop(i)
                return True
        return False

    # ── APPOINTMENT METHODS ───────────────────────────────────────────────────
    def add_appointment(self, appt: Appointment) -> Appointment:
        self._appointments.append(appt)
        self._log_activity("APPOINTMENT_BOOKED",
                           f"Appointment booked: {appt.to_dict()['patientName']} with Dr. {appt.to_dict()['doctorName']}")
        return appt

    def get_all_appointments(self, status: str = None,
                             patient_id: str = None,
                             doctor_id: str = None) -> list[Appointment]:
        results = self._appointments
        if status:
            results = [a for a in results if a.get_status() == status]
        if patient_id:
            results = [a for a in results if a.to_dict()["patientId"] == patient_id]
        if doctor_id:
            results = [a for a in results if a.to_dict()["doctorId"] == doctor_id]
        return results

    def find_appointment(self, appt_id: str) -> Appointment | None:
        for a in self._appointments:
            if a.get_id() == appt_id:
                return a
        return None

    def delete_appointment(self, appt_id: str) -> bool:
        for i, a in enumerate(self._appointments):
            if a.get_id() == appt_id:
                self._appointments.pop(i)
                return True
        return False

    # ── BILL METHODS ──────────────────────────────────────────────────────────
    def add_bill(self, bill: Bill) -> Bill:
        self._bills.append(bill)
        return bill

    def get_all_bills(self, patient_id: str = None, is_paid: bool = None) -> list[Bill]:
        results = self._bills
        if patient_id:
            results = [b for b in results if b.to_dict()["patientId"] == patient_id]
        if is_paid is not None:
            results = [b for b in results if b.is_paid() == is_paid]
        return results

    def find_bill(self, bill_id: str) -> Bill | None:
        for b in self._bills:
            if b.get_id() == bill_id:
                return b
        return None

    # ── DASHBOARD ─────────────────────────────────────────────────────────────
    def get_dashboard_summary(self) -> dict:
        total_revenue = sum(b.to_dict()["total"] for b in self._bills if b.is_paid())
        patients_by_status = {}
        for p in self._patients:
            s = p.get_status()
            patients_by_status[s] = patients_by_status.get(s, 0) + 1
        appointments_by_status = {}
        for a in self._appointments:
            s = a.get_status()
            appointments_by_status[s] = appointments_by_status.get(s, 0) + 1

        return {
            "totalPatients": len(self._patients),
            "totalDoctors": len(self._doctors),
            "totalAppointments": len(self._appointments),
            "pendingAppointments": sum(1 for a in self._appointments
                                       if a.get_status() == Appointment.STATUS_PENDING),
            "unpaidBills": sum(1 for b in self._bills if not b.is_paid()),
            "totalRevenue": total_revenue,
            "patientsByStatus": patients_by_status,
            "appointmentsByStatus": appointments_by_status
        }

    def get_recent_activity(self) -> list[dict]:
        return list(reversed(self._activity_log))

    # ── SAMPLE DATA ───────────────────────────────────────────────────────────
    def _load_sample_data(self):
        """Load realistic sample data so the app is not empty on first run."""
        today = date.today()

        # Doctors
        doctors_data = [
            ("Cardiology", "Cardiologist", 2500),
            ("Neurology", "Neurologist", 3000),
            ("Orthopedics", "Orthopedic Surgeon", 2800),
            ("General Medicine", "General Physician", 1500),
            ("Pediatrics", "Pediatrician", 2000),
        ]
        names = ["Ahmed Khan", "Sara Ali", "Tariq Mehmood", "Ayesha Raza", "Bilal Hussain"]
        phones = ["0301-1234567", "0312-2345678", "0323-3456789", "0334-4567890", "0345-5678901"]

        for i, (dept, spec, fee) in enumerate(doctors_data):
            did = self.new_doctor_id()
            d = Doctor(did, names[i], 35 + i * 3, phones[i], dept, fee * 15, spec, fee)
            self._doctors.append(d)

        # Patients
        patients_info = [
            ("Ali Hassan", 45, "0321-9876543", "Hypertension", "B+"),
            ("Fatima Malik", 32, "0332-8765432", "Diabetes Type 2", "A+"),
            ("Usman Sheikh", 28, "0343-7654321", "Fractured Arm", "O+"),
            ("Zara Qureshi", 55, "0354-6543210", "Cardiac Arrhythmia", "AB-"),
            ("Hamza Iqbal", 8, "0365-5432109", "Fever & Flu", "A-"),
        ]
        statuses = ["ADMITTED", "OUTPATIENT", "ADMITTED", "ADMITTED", "DISCHARGED"]

        for i, (name, age, phone, disease, blood) in enumerate(patients_info):
            pid = self.new_patient_id()
            doctor_id = self._doctors[i % len(self._doctors)].get_staff_id()
            p = Patient(pid, name, age, phone, disease, blood, doctor_id)
            p.set_status(statuses[i])
            self._patients.append(p)
            self._log_activity("PATIENT_REGISTERED", f"Patient {name} registered")

        # Appointments
        appt_data = [
            (0, 0, str(today + timedelta(days=1)), "10:00 AM", "Routine Checkup"),
            (1, 3, str(today + timedelta(days=1)), "11:30 AM", "Blood Sugar Monitoring"),
            (2, 2, str(today + timedelta(days=2)), "09:00 AM", "Fracture Follow-up"),
            (3, 0, str(today + timedelta(days=2)), "02:00 PM", "ECG Review"),
            (4, 4, str(today + timedelta(days=3)), "04:00 PM", "Vaccination"),
        ]
        conf_statuses = ["CONFIRMED", "PENDING", "CONFIRMED", "PENDING", "CONFIRMED"]

        for i, (p_idx, d_idx, appt_date, appt_time, reason) in enumerate(appt_data):
            p = self._patients[p_idx]
            d = self._doctors[d_idx]
            aid = self.new_appointment_id()
            a = Appointment(aid, p.get_id(), p.get_name(),
                            d.get_staff_id(), d.get_name(),
                            appt_date, appt_time, reason)
            a.set_status(conf_statuses[i])
            self._appointments.append(a)
            self._log_activity("APPOINTMENT_BOOKED",
                               f"Appointment booked: {p.get_name()} with Dr. {d.get_name()}")

        # Bills
        for i, p in enumerate(self._patients[:4]):
            d = self._doctors[i % len(self._doctors)]
            bid = self.new_bill_id()
            medicine_cost = [500, 1200, 800, 300][i]
            other = [200, 500, 1500, 0][i]
            b = Bill(bid, p.get_id(), p.get_name(),
                     d.get_consultation_fee(), medicine_cost, other)
            if i % 2 == 0:
                b.pay()
                self._log_activity("BILL_PAID", f"Bill paid for {p.get_name()}")
            self._bills.append(b)
