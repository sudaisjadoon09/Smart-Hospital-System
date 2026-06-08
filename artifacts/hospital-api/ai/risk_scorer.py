# =====================================================
# AI FEATURE: PATIENT RISK ASSESSMENT
# =====================================================
# This AI assigns a risk score to a patient based on their
# medical profile: age, disease, current status.
#
# In BS AI terms: this is a "Scoring Model" — assigns numerical
# weights to risk factors to compute a total risk level.
# Similar to a simple Machine Learning prediction model!

class RiskScorer:
    """
    AI Risk Scorer for patients.
    Computes a 0-100 risk score based on age, disease, and status.
    """

    # High-risk diseases and their risk weights
    HIGH_RISK_DISEASES = {
        "cardiac": 40,
        "heart attack": 50,
        "stroke": 50,
        "cancer": 45,
        "diabetes": 25,
        "hypertension": 20,
        "kidney failure": 40,
        "liver failure": 40,
        "sepsis": 50,
        "pneumonia": 30,
        "covid": 25,
        "copd": 30,
        "arrhythmia": 35,
    }

    # Age-based risk weights
    @staticmethod
    def _age_risk(age: int) -> int:
        if age >= 70:
            return 30
        elif age >= 60:
            return 20
        elif age >= 50:
            return 15
        elif age >= 40:
            return 10
        elif age <= 5:
            return 20  # young children also high risk
        else:
            return 5

    def compute_risk(self, patient_dict: dict) -> dict:
        """
        Takes patient data and returns a risk assessment.
        
        Returns: riskLevel, score (0-100), factors[], recommendation
        """
        score = 0
        factors = []

        # Factor 1: Age risk
        age = patient_dict.get("age", 30)
        age_score = self._age_risk(age)
        if age_score >= 20:
            factors.append(f"High-risk age group ({age} years)")
        elif age_score >= 10:
            factors.append(f"Moderate age-related risk ({age} years)")
        score += age_score

        # Factor 2: Disease risk
        disease = patient_dict.get("disease", "").lower()
        disease_score = 0
        matched_disease = None
        for keyword, risk_weight in self.HIGH_RISK_DISEASES.items():
            if keyword in disease:
                disease_score = risk_weight
                matched_disease = keyword
                break

        if matched_disease:
            factors.append(f"High-risk condition: {patient_dict.get('disease')}")
            score += disease_score
        else:
            score += 10  # base disease score
            factors.append("Medical condition under monitoring")

        # Factor 3: Current admission status
        status = patient_dict.get("status", "OUTPATIENT")
        if status == "ADMITTED":
            score += 20
            factors.append("Currently hospitalized (active care needed)")
        elif status == "OUTPATIENT":
            score += 5

        # Factor 4: Multiple symptoms (indicated by disease name length/complexity)
        if len(disease.split()) >= 3:
            score += 10
            factors.append("Complex multi-symptom condition")

        # Cap score at 100
        score = min(score, 100)

        # Determine risk level
        if score >= 75:
            risk_level = "CRITICAL"
            recommendation = ("Immediate medical attention required. Place under intensive "
                              "monitoring and consult specialists immediately.")
        elif score >= 50:
            risk_level = "HIGH"
            recommendation = ("Close monitoring required. Schedule specialist consultations "
                              "and review medication regimen regularly.")
        elif score >= 25:
            risk_level = "MEDIUM"
            recommendation = ("Regular follow-up recommended. Monitor vital signs and "
                              "maintain treatment adherence.")
        else:
            risk_level = "LOW"
            recommendation = ("Stable condition. Maintain regular check-ups and a healthy "
                              "lifestyle to prevent complications.")

        return {
            "patientId": patient_dict.get("id"),
            "riskLevel": risk_level,
            "score": score,
            "factors": factors,
            "recommendation": recommendation
        }
