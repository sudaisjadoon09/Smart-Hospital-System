from flask import Blueprint, request, jsonify
from models.hospital import Hospital
from models.appointment import Appointment

appointments_bp = Blueprint("appointments", __name__)

def hospital():
    return Hospital.get_instance()

@appointments_bp.route("/appointments", methods=["GET"])
def list_appointments():
    status = request.args.get("status")
    patient_id = request.args.get("patientId")
    doctor_id = request.args.get("doctorId")
    appointments = hospital().get_all_appointments(
        status=status, patient_id=patient_id, doctor_id=doctor_id
    )
    return jsonify([a.to_dict() for a in appointments])

@appointments_bp.route("/appointments", methods=["POST"])
def create_appointment():
    data = request.get_json()
    if not data:
        return jsonify({"error": "No data provided"}), 400

    required = ["patientId", "doctorId", "date", "time", "reason"]
    for field in required:
        if field not in data:
            return jsonify({"error": f"Missing field: {field}"}), 400

    h = hospital()

    # Look up patient and doctor names
    patient = h.find_patient(data["patientId"])
    doctor = h.find_doctor(data["doctorId"])

    if not patient:
        return jsonify({"error": "Patient not found"}), 404
    if not doctor:
        return jsonify({"error": "Doctor not found"}), 404

    aid = h.new_appointment_id()
    appt = Appointment(
        appointment_id=aid,
        patient_id=patient.get_id(),
        patient_name=patient.get_name(),
        doctor_id=doctor.get_staff_id(),
        doctor_name=doctor.get_name(),
        date=data["date"],
        time=data["time"],
        reason=data["reason"]
    )
    h.add_appointment(appt)
    return jsonify(appt.to_dict()), 201

@appointments_bp.route("/appointments/<appt_id>", methods=["GET"])
def get_appointment(appt_id):
    a = hospital().find_appointment(appt_id)
    if not a:
        return jsonify({"error": "Appointment not found"}), 404
    return jsonify(a.to_dict())

@appointments_bp.route("/appointments/<appt_id>", methods=["PATCH"])
def update_appointment(appt_id):
    a = hospital().find_appointment(appt_id)
    if not a:
        return jsonify({"error": "Appointment not found"}), 404

    data = request.get_json() or {}

    # Handle status change
    if "status" in data:
        new_status = data["status"]
        if new_status == Appointment.STATUS_CONFIRMED:
            a.confirm()
        elif new_status == Appointment.STATUS_CANCELLED:
            a.cancel()
        else:
            a.set_status(new_status)

    # Handle reschedule
    if "date" in data and "time" in data:
        a.reschedule(data["date"], data["time"])
    elif "date" in data:
        a._date = data["date"]
    elif "time" in data:
        a._time = data["time"]

    return jsonify(a.to_dict())

@appointments_bp.route("/appointments/<appt_id>", methods=["DELETE"])
def delete_appointment(appt_id):
    deleted = hospital().delete_appointment(appt_id)
    if not deleted:
        return jsonify({"error": "Appointment not found"}), 404
    return "", 204
