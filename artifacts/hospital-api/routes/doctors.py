from flask import Blueprint, request, jsonify
from models.hospital import Hospital
from models.doctor import Doctor

doctors_bp = Blueprint("doctors", __name__)

def hospital():
    return Hospital.get_instance()

@doctors_bp.route("/doctors", methods=["GET"])
def list_doctors():
    specialization = request.args.get("specialization")
    available_str = request.args.get("available")
    available = None
    if available_str is not None:
        available = available_str.lower() == "true"
    doctors = hospital().get_all_doctors(specialization=specialization, available=available)
    return jsonify([d.to_dict() for d in doctors])

@doctors_bp.route("/doctors", methods=["POST"])
def create_doctor():
    data = request.get_json()
    if not data:
        return jsonify({"error": "No data provided"}), 400

    required = ["name", "age", "phone", "department", "specialization", "consultationFee", "salary"]
    for field in required:
        if field not in data:
            return jsonify({"error": f"Missing field: {field}"}), 400

    h = hospital()
    did = h.new_doctor_id()
    d = Doctor(
        doctor_id=did,
        name=data["name"],
        age=int(data["age"]),
        phone=data["phone"],
        department=data["department"],
        salary=float(data["salary"]),
        specialization=data["specialization"],
        consultation_fee=float(data["consultationFee"])
    )
    if "available" in data:
        d.set_available(bool(data["available"]))
    h.add_doctor(d)
    return jsonify(d.to_dict()), 201

@doctors_bp.route("/doctors/<doctor_id>", methods=["GET"])
def get_doctor(doctor_id):
    d = hospital().find_doctor(doctor_id)
    if not d:
        return jsonify({"error": "Doctor not found"}), 404
    return jsonify(d.to_dict())

@doctors_bp.route("/doctors/<doctor_id>", methods=["PATCH"])
def update_doctor(doctor_id):
    d = hospital().find_doctor(doctor_id)
    if not d:
        return jsonify({"error": "Doctor not found"}), 404

    data = request.get_json() or {}
    if "name" in data:
        d.set_name(data["name"])
    if "age" in data:
        d.set_age(int(data["age"]))
    if "phone" in data:
        d.set_phone(data["phone"])
    if "department" in data:
        d.set_department(data["department"])
    if "specialization" in data:
        d.set_specialization(data["specialization"])
    if "consultationFee" in data:
        d.set_consultation_fee(float(data["consultationFee"]))
    if "available" in data:
        d.set_available(bool(data["available"]))

    return jsonify(d.to_dict())

@doctors_bp.route("/doctors/<doctor_id>", methods=["DELETE"])
def delete_doctor(doctor_id):
    deleted = hospital().delete_doctor(doctor_id)
    if not deleted:
        return jsonify({"error": "Doctor not found"}), 404
    return "", 204
