# =====================================================
# AI FEATURE: SYMPTOM CHECKER
# =====================================================
# This is a rule-based AI system — perfect for beginners!
# It uses a knowledge base (dictionary) to match symptoms
# to possible diseases and recommends the right specialist.
#
# In BS AI terms: this is an "Expert System" — a classic AI technique
# that encodes human expert knowledge as IF-THEN rules.

class SymptomChecker:
    """
    AI Symptom Checker using rule-based expert system logic.
    Matches symptoms to diseases and recommends specialists.
    """

    # Knowledge base: symptom → (diseases, specialist, urgency)
    # This is like a doctor's decision tree encoded as data!
    KNOWLEDGE_BASE = {
        "chest pain": {
            "diseases": ["Cardiac Arrest", "Angina", "Heart Attack", "Costochondritis"],
            "specialist": "Cardiologist",
            "urgency": "EMERGENCY",
            "advice": "Seek emergency care immediately. Do not drive yourself."
        },
        "shortness of breath": {
            "diseases": ["Asthma", "COPD", "Pneumonia", "Anxiety Attack"],
            "specialist": "Pulmonologist",
            "urgency": "HIGH",
            "advice": "Sit upright, remain calm, and seek medical attention soon."
        },
        "fever": {
            "diseases": ["Flu", "COVID-19", "Typhoid", "Malaria", "Dengue"],
            "specialist": "General Physician",
            "urgency": "MEDIUM",
            "advice": "Rest, stay hydrated, take paracetamol, and monitor temperature."
        },
        "headache": {
            "diseases": ["Migraine", "Tension Headache", "Hypertension", "Sinusitis"],
            "specialist": "Neurologist",
            "urgency": "MEDIUM",
            "advice": "Rest in a dark quiet room. If severe or sudden, seek immediate care."
        },
        "joint pain": {
            "diseases": ["Arthritis", "Gout", "Rheumatoid Arthritis", "Lupus"],
            "specialist": "Orthopedic Surgeon",
            "urgency": "LOW",
            "advice": "Apply ice/heat packs, rest, and avoid strenuous activity."
        },
        "dizziness": {
            "diseases": ["Vertigo", "Low Blood Pressure", "Anemia", "Inner Ear Infection"],
            "specialist": "Neurologist",
            "urgency": "MEDIUM",
            "advice": "Sit or lie down immediately to prevent falls. Avoid driving."
        },
        "nausea": {
            "diseases": ["Gastritis", "Food Poisoning", "Appendicitis", "Pregnancy"],
            "specialist": "Gastroenterologist",
            "urgency": "LOW",
            "advice": "Stay hydrated with small sips of water. Avoid solid food temporarily."
        },
        "vomiting": {
            "diseases": ["Food Poisoning", "Gastroenteritis", "Appendicitis"],
            "specialist": "Gastroenterologist",
            "urgency": "MEDIUM",
            "advice": "Stay hydrated. If vomiting blood, go to emergency immediately."
        },
        "cough": {
            "diseases": ["Common Cold", "Flu", "Bronchitis", "COVID-19", "Pneumonia"],
            "specialist": "General Physician",
            "urgency": "LOW",
            "advice": "Stay warm, drink warm fluids, use honey-lemon remedy."
        },
        "fatigue": {
            "diseases": ["Anemia", "Diabetes", "Hypothyroidism", "Depression"],
            "specialist": "General Physician",
            "urgency": "LOW",
            "advice": "Get adequate sleep, eat balanced meals, and reduce stress."
        },
        "abdominal pain": {
            "diseases": ["Appendicitis", "Gastritis", "IBS", "Kidney Stones"],
            "specialist": "Gastroenterologist",
            "urgency": "HIGH",
            "advice": "Avoid eating, monitor for fever. Severe pain needs emergency care."
        },
        "back pain": {
            "diseases": ["Muscle Strain", "Herniated Disc", "Kidney Infection", "Sciatica"],
            "specialist": "Orthopedic Surgeon",
            "urgency": "LOW",
            "advice": "Rest, apply heat/ice, gentle stretching. Avoid heavy lifting."
        },
        "blurred vision": {
            "diseases": ["Glaucoma", "Diabetes", "Hypertension", "Migraine"],
            "specialist": "Ophthalmologist",
            "urgency": "HIGH",
            "advice": "Avoid driving. If sudden, seek emergency care — possible stroke."
        },
        "skin rash": {
            "diseases": ["Allergy", "Eczema", "Chickenpox", "Contact Dermatitis"],
            "specialist": "Dermatologist",
            "urgency": "LOW",
            "advice": "Avoid scratching, use antihistamine cream, see a dermatologist."
        },
        "sore throat": {
            "diseases": ["Strep Throat", "Tonsillitis", "Pharyngitis", "Flu"],
            "specialist": "ENT Specialist",
            "urgency": "LOW",
            "advice": "Gargle warm salt water, rest your voice, drink warm liquids."
        },
    }

    # Urgency priority (higher = more urgent)
    URGENCY_PRIORITY = {
        "EMERGENCY": 4,
        "HIGH": 3,
        "MEDIUM": 2,
        "LOW": 1
    }

    def check(self, symptoms: list[str]) -> dict:
        """
        Main AI function: takes a list of symptoms and returns
        possible diseases, recommended specialist, urgency level, and advice.
        
        This is an expert system — it scores each matched symptom
        and returns the most likely diagnosis.
        """
        if not symptoms:
            return {
                "possibleDiseases": [],
                "recommendedSpecialist": "General Physician",
                "urgencyLevel": "LOW",
                "advice": "Please provide symptoms for analysis.",
                "confidenceScore": 0.0
            }

        # Normalize symptoms to lowercase
        normalized = [s.lower().strip() for s in symptoms]

        # Collect all matches
        matched = []
        for symptom in normalized:
            # Exact match first, then partial match
            for key, data in self.KNOWLEDGE_BASE.items():
                if key in symptom or symptom in key:
                    matched.append((key, data))
                    break

        if not matched:
            return {
                "possibleDiseases": ["Unknown — please consult a general physician"],
                "recommendedSpecialist": "General Physician",
                "urgencyLevel": "LOW",
                "advice": "No specific match found. Please visit a general physician for proper diagnosis.",
                "confidenceScore": 0.1
            }

        # Find highest urgency among matched symptoms
        top_match = max(matched, key=lambda x: self.URGENCY_PRIORITY.get(x[1]["urgency"], 0))

        # Collect all unique possible diseases from all matched symptoms
        all_diseases = []
        for _, data in matched:
            for d in data["diseases"]:
                if d not in all_diseases:
                    all_diseases.append(d)

        # Confidence: ratio of matched symptoms to total symptoms entered
        confidence = round(len(matched) / len(normalized), 2)

        return {
            "possibleDiseases": all_diseases[:5],   # top 5 possible diseases
            "recommendedSpecialist": top_match[1]["specialist"],
            "urgencyLevel": top_match[1]["urgency"],
            "advice": top_match[1]["advice"],
            "confidenceScore": confidence
        }
