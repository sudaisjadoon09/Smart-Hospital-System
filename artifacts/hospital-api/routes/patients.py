from flask import Blueprint, request, jsonify
from models.hospital import Hospital
from models.patient import Patient

patients_bp = Blueprint("patients", __name__)

def hospital():
    return Hospital.get_instance()

@patients_bp.route("/patients", methods=["GET"])
def list_patients():
    search = request.args.get("search")
    disease = request.args.get("disease")
    patients = hospital().get_all_patients(search=search, disease=disease)
    return jsonify([p.to_dict() for p in patients])

@patients_bp.route("/patients", methods=["POST"])
def create_patient():
    data = request.get_json()
    if not data:
        return jsonify({"error": "No data provided"}), 400

    required = ["name", "age", "phone", "disease", "bloodGroup"]
    for field in required:
        if field not in data:
            return jsonify({"error": f"Missing field: {field}"}), 400

    h = hospital()
    pid = h.new_patient_id()
    p = Patient(
        patient_id=pid,
        name=data["name"],
        age=int(data["age"]),
        phone=data["phone"],
        disease=data["disease"],
        blood_group=data["bloodGroup"],
        assigned_doctor_id=data.get("assignedDoctorId"),
        notes=data.get("notes")
    )
    h.add_patient(p)
    return jsonify(p.to_dict()), 201

@patients_bp.route("/patients/<patient_id>", methods=["GET"])
def get_patient(patient_id):
    p = hospital().find_patient(patient_id)
    if not p:
        return jsonify({"error": "Patient not found"}), 404
    return jsonify(p.to_dict())

@patients_bp.route("/patients/<patient_id>", methods=["PATCH"])
def update_patient(patient_id):
    p = hospital().find_patient(patient_id)
    if not p:
        return jsonify({"error": "Patient not found"}), 404

    data = request.get_json() or {}
    if "name" in data:
        p.set_name(data["name"])
    if "age" in data:
        p.set_age(int(data["age"]))
    if "phone" in data:
        p.set_phone(data["phone"])
    if "disease" in data:
        p.set_disease(data["disease"])
    if "status" in data:
        p.set_status(data["status"])
    if "assignedDoctorId" in data:
        p.set_assigned_doctor(data["assignedDoctorId"])
    if "notes" in data:
        p.set_notes(data["notes"])

    return jsonify(p.to_dict())

@patients_bp.route("/patients/<patient_id>", methods=["DELETE"])
def delete_patient(patient_id):
    deleted = hospital().delete_patient(patient_id)
    if not deleted:
        return jsonify({"error": "Patient not found"}), 404
    return "", 204
