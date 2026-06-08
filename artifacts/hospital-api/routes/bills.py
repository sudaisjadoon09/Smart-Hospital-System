from flask import Blueprint, request, jsonify
from models.hospital import Hospital
from models.bill import Bill

bills_bp = Blueprint("bills", __name__)

def hospital():
    return Hospital.get_instance()

@bills_bp.route("/bills", methods=["GET"])
def list_bills():
    patient_id = request.args.get("patientId")
    is_paid_str = request.args.get("isPaid")
    is_paid = None
    if is_paid_str is not None:
        is_paid = is_paid_str.lower() == "true"
    bills = hospital().get_all_bills(patient_id=patient_id, is_paid=is_paid)
    return jsonify([b.to_dict() for b in bills])

@bills_bp.route("/bills", methods=["POST"])
def create_bill():
    data = request.get_json()
    if not data:
        return jsonify({"error": "No data provided"}), 400

    required = ["patientId", "consultationFee"]
    for field in required:
        if field not in data:
            return jsonify({"error": f"Missing field: {field}"}), 400

    h = hospital()
    patient = h.find_patient(data["patientId"])
    if not patient:
        return jsonify({"error": "Patient not found"}), 404

    bid = h.new_bill_id()
    b = Bill(
        bill_id=bid,
        patient_id=patient.get_id(),
        patient_name=patient.get_name(),
        consultation_fee=float(data["consultationFee"]),
        medicine_cost=float(data.get("medicineCost", 0)),
        other_charges=float(data.get("otherCharges", 0))
    )
    h.add_bill(b)
    return jsonify(b.to_dict()), 201

@bills_bp.route("/bills/<bill_id>", methods=["GET"])
def get_bill(bill_id):
    b = hospital().find_bill(bill_id)
    if not b:
        return jsonify({"error": "Bill not found"}), 404
    return jsonify(b.to_dict())

@bills_bp.route("/bills/<bill_id>", methods=["PATCH"])
def update_bill(bill_id):
    b = hospital().find_bill(bill_id)
    if not b:
        return jsonify({"error": "Bill not found"}), 404

    data = request.get_json() or {}
    if "medicineCost" in data:
        b.set_medicine_cost(float(data["medicineCost"]))
    if "otherCharges" in data:
        b.set_other_charges(float(data["otherCharges"]))
    if "isPaid" in data and data["isPaid"]:
        b.pay()

    return jsonify(b.to_dict())
