from flask import Blueprint, request, jsonify
from models.hospital import Hospital
from ai.symptom_checker import SymptomChecker
from ai.risk_scorer import RiskScorer

ai_bp = Blueprint("ai", __name__)

# Create AI instances (they're stateless, so one instance is fine)
symptom_checker = SymptomChecker()
risk_scorer = RiskScorer()

def hospital():
    return Hospital.get_instance()

@ai_bp.route("/ai/symptom-check", methods=["POST"])
def check_symptoms():
    """AI Symptom Checker — takes a list of symptoms, returns diagnosis."""
    data = request.get_json()
    if not data or "symptoms" not in data:
        return jsonify({"error": "Missing 'symptoms' list"}), 400

    symptoms = data["symptoms"]
    if not isinstance(symptoms, list):
        return jsonify({"error": "'symptoms' must be a list"}), 400

    result = symptom_checker.check(symptoms)
    return jsonify(result)

@ai_bp.route("/ai/risk-score/<patient_id>", methods=["GET"])
def get_risk_score(patient_id):
    """AI Risk Scorer — assesses patient risk based on their medical profile."""
    patient = hospital().find_patient(patient_id)
    if not patient:
        return jsonify({"error": "Patient not found"}), 404

    risk = risk_scorer.compute_risk(patient.to_dict())
    return jsonify(risk)
