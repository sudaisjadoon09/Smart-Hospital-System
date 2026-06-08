package hospital.ai;

import java.util.*;

// =====================================================
// AI FEATURE: SYMPTOM CHECKER (Expert System)
// =====================================================
// This is a rule-based AI system — perfect for beginners!
// It uses a knowledge base (HashMap) to match symptoms
// to possible diseases and recommends the right specialist.
//
// In BS AI terms: this is an "Expert System" — a classic AI technique
// that encodes human expert knowledge as IF-THEN rules.
// It's the same idea as IBM's early medical AI systems!

public class SymptomChecker {

    // Knowledge base: symptom keyword → disease info
    // This is like a doctor's decision tree encoded as data!
    private static final Map<String, SymptomData> KNOWLEDGE_BASE = new LinkedHashMap<>();

    // Inner class to hold symptom data
    public static class SymptomData {
        public final List<String> diseases;
        public final String specialist;
        public final String urgency;   // LOW, MEDIUM, HIGH, EMERGENCY
        public final String advice;

        SymptomData(String[] diseases, String specialist, String urgency, String advice) {
            this.diseases   = Arrays.asList(diseases);
            this.specialist = specialist;
            this.urgency    = urgency;
            this.advice     = advice;
        }
    }

    // Urgency priority for comparison (higher = more urgent)
    private static final Map<String, Integer> URGENCY_PRIORITY = new HashMap<>();

    static {
        // Load the knowledge base
        KNOWLEDGE_BASE.put("chest pain",    new SymptomData(
            new String[]{"Cardiac Arrest","Angina","Heart Attack","Costochondritis"},
            "Cardiologist", "EMERGENCY", "Seek emergency care immediately. Do not drive yourself."));

        KNOWLEDGE_BASE.put("shortness of breath", new SymptomData(
            new String[]{"Asthma","COPD","Pneumonia","Anxiety Attack"},
            "Pulmonologist", "HIGH", "Sit upright, remain calm, and seek medical attention soon."));

        KNOWLEDGE_BASE.put("fever", new SymptomData(
            new String[]{"Flu","COVID-19","Typhoid","Malaria","Dengue"},
            "General Physician", "MEDIUM", "Rest, stay hydrated, take paracetamol, monitor temperature."));

        KNOWLEDGE_BASE.put("headache", new SymptomData(
            new String[]{"Migraine","Tension Headache","Hypertension","Sinusitis"},
            "Neurologist", "MEDIUM", "Rest in a dark quiet room. Sudden severe headache needs emergency care."));

        KNOWLEDGE_BASE.put("joint pain", new SymptomData(
            new String[]{"Arthritis","Gout","Rheumatoid Arthritis","Lupus"},
            "Orthopedic Surgeon", "LOW", "Apply ice/heat packs, rest, and avoid strenuous activity."));

        KNOWLEDGE_BASE.put("dizziness", new SymptomData(
            new String[]{"Vertigo","Low Blood Pressure","Anemia","Inner Ear Infection"},
            "Neurologist", "MEDIUM", "Sit or lie down immediately to prevent falls. Avoid driving."));

        KNOWLEDGE_BASE.put("nausea", new SymptomData(
            new String[]{"Gastritis","Food Poisoning","Appendicitis","Pregnancy"},
            "Gastroenterologist", "LOW", "Stay hydrated with small sips of water. Avoid solid food."));

        KNOWLEDGE_BASE.put("vomiting", new SymptomData(
            new String[]{"Food Poisoning","Gastroenteritis","Appendicitis"},
            "Gastroenterologist", "MEDIUM", "Stay hydrated. Vomiting blood = emergency immediately."));

        KNOWLEDGE_BASE.put("cough", new SymptomData(
            new String[]{"Common Cold","Flu","Bronchitis","COVID-19","Pneumonia"},
            "General Physician", "LOW", "Stay warm, drink warm fluids, use honey-lemon remedy."));

        KNOWLEDGE_BASE.put("fatigue", new SymptomData(
            new String[]{"Anemia","Diabetes","Hypothyroidism","Depression"},
            "General Physician", "LOW", "Get adequate sleep, eat balanced meals, reduce stress."));

        KNOWLEDGE_BASE.put("abdominal pain", new SymptomData(
            new String[]{"Appendicitis","Gastritis","IBS","Kidney Stones"},
            "Gastroenterologist", "HIGH", "Avoid eating. Severe pain needs emergency care."));

        KNOWLEDGE_BASE.put("back pain", new SymptomData(
            new String[]{"Muscle Strain","Herniated Disc","Kidney Infection","Sciatica"},
            "Orthopedic Surgeon", "LOW", "Rest, apply heat/ice, gentle stretching. Avoid heavy lifting."));

        KNOWLEDGE_BASE.put("blurred vision", new SymptomData(
            new String[]{"Glaucoma","Diabetes","Hypertension","Migraine"},
            "Ophthalmologist", "HIGH", "Avoid driving. Sudden blurred vision may indicate stroke."));

        KNOWLEDGE_BASE.put("skin rash", new SymptomData(
            new String[]{"Allergy","Eczema","Chickenpox","Contact Dermatitis"},
            "Dermatologist", "LOW", "Avoid scratching, use antihistamine cream, see a dermatologist."));

        KNOWLEDGE_BASE.put("sore throat", new SymptomData(
            new String[]{"Strep Throat","Tonsillitis","Pharyngitis","Flu"},
            "ENT Specialist", "LOW", "Gargle warm salt water, rest your voice, drink warm liquids."));

        // Urgency priority map
        URGENCY_PRIORITY.put("EMERGENCY", 4);
        URGENCY_PRIORITY.put("HIGH",      3);
        URGENCY_PRIORITY.put("MEDIUM",    2);
        URGENCY_PRIORITY.put("LOW",       1);
    }

    // =====================================================
    // MAIN AI METHOD: check(symptoms)
    // =====================================================
    // Takes a list of symptoms → returns diagnosis result
    // This is the core "intelligence" of our expert system.

    public Map<String, Object> check(List<String> symptoms) {
        if (symptoms == null || symptoms.isEmpty()) {
            return noMatchResult();
        }

        // Find all matching knowledge base entries
        List<Map.Entry<String, SymptomData>> matches = new ArrayList<>();
        for (String symptom : symptoms) {
            String lower = symptom.toLowerCase().trim();
            for (Map.Entry<String, SymptomData> entry : KNOWLEDGE_BASE.entrySet()) {
                if (lower.contains(entry.getKey()) || entry.getKey().contains(lower)) {
                    matches.add(entry);
                    break;  // one match per symptom input
                }
            }
        }

        if (matches.isEmpty()) return noMatchResult();

        // Find the highest-urgency match
        Map.Entry<String, SymptomData> topMatch = matches.stream()
                .max(Comparator.comparingInt(e -> URGENCY_PRIORITY.getOrDefault(e.getValue().urgency, 0)))
                .orElse(matches.get(0));

        // Collect all unique diseases from all matched symptoms
        List<String> allDiseases = new ArrayList<>();
        for (Map.Entry<String, SymptomData> m : matches) {
            for (String disease : m.getValue().diseases) {
                if (!allDiseases.contains(disease)) allDiseases.add(disease);
            }
        }

        // Confidence: how many symptoms we matched / total symptoms entered
        double confidence = (double) matches.size() / symptoms.size();

        Map<String, Object> result = new HashMap<>();
        result.put("possibleDiseases",       allDiseases.subList(0, Math.min(5, allDiseases.size())));
        result.put("recommendedSpecialist",  topMatch.getValue().specialist);
        result.put("urgencyLevel",           topMatch.getValue().urgency);
        result.put("advice",                 topMatch.getValue().advice);
        result.put("confidenceScore",        Math.round(confidence * 100.0) / 100.0);
        return result;
    }

    private Map<String, Object> noMatchResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("possibleDiseases",      List.of("Unknown — please consult a general physician"));
        result.put("recommendedSpecialist", "General Physician");
        result.put("urgencyLevel",          "LOW");
        result.put("advice",                "No specific match found. Please visit a general physician.");
        result.put("confidenceScore",       0.1);
        return result;
    }
}
