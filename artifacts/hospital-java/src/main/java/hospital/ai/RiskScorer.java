package hospital.ai;

import java.util.*;

// =====================================================
// AI FEATURE: PATIENT RISK ASSESSMENT (Scoring Model)
// =====================================================
// This AI assigns a risk score to a patient based on their
// medical profile: age, disease, current status.
//
// In BS AI terms: this is a "Weighted Scoring Model" — assigns
// numerical weights to risk factors to compute a total risk level.
// This is the foundation of many real medical AI systems!

public class RiskScorer {

    // High-risk diseases and their weight (how much they increase risk score)
    private static final Map<String, Integer> HIGH_RISK_DISEASES = new LinkedHashMap<>();

    static {
        HIGH_RISK_DISEASES.put("cardiac",        40);
        HIGH_RISK_DISEASES.put("heart attack",   50);
        HIGH_RISK_DISEASES.put("stroke",         50);
        HIGH_RISK_DISEASES.put("cancer",         45);
        HIGH_RISK_DISEASES.put("diabetes",       25);
        HIGH_RISK_DISEASES.put("hypertension",   20);
        HIGH_RISK_DISEASES.put("kidney failure", 40);
        HIGH_RISK_DISEASES.put("liver failure",  40);
        HIGH_RISK_DISEASES.put("sepsis",         50);
        HIGH_RISK_DISEASES.put("pneumonia",      30);
        HIGH_RISK_DISEASES.put("covid",          25);
        HIGH_RISK_DISEASES.put("copd",           30);
        HIGH_RISK_DISEASES.put("arrhythmia",     35);
        HIGH_RISK_DISEASES.put("fracture",       15);
        HIGH_RISK_DISEASES.put("fever",          10);
    }

    // =====================================================
    // MAIN AI METHOD: computeRisk(patientMap)
    // =====================================================
    // Computes a 0-100 risk score based on multiple factors.

    public Map<String, Object> computeRisk(Map<String, Object> patient) {
        int score = 0;
        List<String> factors = new ArrayList<>();

        // ---- Factor 1: Age-based risk ----
        int age = patient.get("age") instanceof Number ? ((Number) patient.get("age")).intValue() : 30;
        int ageScore = getAgeScore(age);
        score += ageScore;
        if (ageScore >= 20) {
            factors.add("High-risk age group (" + age + " years)");
        } else if (ageScore >= 10) {
            factors.add("Moderate age-related risk (" + age + " years)");
        }

        // ---- Factor 2: Disease-based risk ----
        String disease = patient.get("disease") != null ? patient.get("disease").toString().toLowerCase() : "";
        int diseaseScore = 10;  // base score for any medical condition
        String matchedDisease = null;
        for (Map.Entry<String, Integer> entry : HIGH_RISK_DISEASES.entrySet()) {
            if (disease.contains(entry.getKey())) {
                diseaseScore  = entry.getValue();
                matchedDisease = entry.getKey();
                break;
            }
        }
        score += diseaseScore;
        if (matchedDisease != null) {
            factors.add("High-risk condition: " + patient.get("disease"));
        } else {
            factors.add("Medical condition under monitoring");
        }

        // ---- Factor 3: Current admission status ----
        String status = patient.get("status") != null ? patient.get("status").toString() : "OUTPATIENT";
        if ("ADMITTED".equals(status)) {
            score += 20;
            factors.add("Currently hospitalized (active care needed)");
        } else if ("OUTPATIENT".equals(status)) {
            score += 5;
        }

        // ---- Factor 4: Complex condition (multiple keywords in disease name) ----
        if (disease.split("\\s+").length >= 3) {
            score += 10;
            factors.add("Complex multi-symptom condition");
        }

        // Cap at 100
        score = Math.min(score, 100);

        // Determine risk level based on score
        String riskLevel;
        String recommendation;

        if (score >= 75) {
            riskLevel = "CRITICAL";
            recommendation = "Immediate medical attention required. Place under intensive "
                           + "monitoring and consult specialists immediately.";
        } else if (score >= 50) {
            riskLevel = "HIGH";
            recommendation = "Close monitoring required. Schedule specialist consultations "
                           + "and review medication regimen regularly.";
        } else if (score >= 25) {
            riskLevel = "MEDIUM";
            recommendation = "Regular follow-up recommended. Monitor vital signs and "
                           + "maintain treatment adherence.";
        } else {
            riskLevel = "LOW";
            recommendation = "Stable condition. Maintain regular check-ups and a healthy "
                           + "lifestyle to prevent complications.";
        }

        Map<String, Object> result = new HashMap<>();
        result.put("patientId",      patient.get("id"));
        result.put("riskLevel",      riskLevel);
        result.put("score",          score);
        result.put("factors",        factors);
        result.put("recommendation", recommendation);
        return result;
    }

    // Age-based risk weight
    private int getAgeScore(int age) {
        if      (age >= 70) return 30;
        else if (age >= 60) return 20;
        else if (age >= 50) return 15;
        else if (age >= 40) return 10;
        else if (age <= 5)  return 20;  // young children also higher risk
        else                return 5;
    }
}
