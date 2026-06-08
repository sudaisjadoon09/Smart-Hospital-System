package hospital.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hospital.Hospital;
import hospital.ai.RiskScorer;
import hospital.ai.SymptomChecker;
import hospital.model.Patient;
import hospital.server.BaseHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;

// Handles AI routes: /api/ai/symptom-check  and  /api/ai/risk-score/{patientId}
public class AiHandler extends BaseHandler implements HttpHandler {

    private final Hospital       hospital       = Hospital.getInstance();
    private final SymptomChecker symptomChecker = new SymptomChecker();
    private final RiskScorer     riskScorer     = new RiskScorer();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;

        String path   = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();

        if (path.startsWith("/api/ai/symptom-check")) {
            if ("POST".equals(method)) handleSymptomCheck(ex);
            else sendError(ex, 405, "Method not allowed");

        } else if (path.startsWith("/api/ai/risk-score/")) {
            if ("GET".equals(method)) {
                String patientId = extractId(path, "/api/ai/risk-score");
                handleRiskScore(ex, patientId);
            } else {
                sendError(ex, 405, "Method not allowed");
            }
        } else {
            sendError(ex, 404, "Not found");
        }
    }

    // POST /api/ai/symptom-check
    // Body: { "symptoms": ["fever", "headache", "cough"] }
    private void handleSymptomCheck(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);
        if (!body.containsKey("symptoms")) {
            sendError(ex, 400, "Missing 'symptoms' list"); return;
        }
        List<String> symptoms = (List<String>) body.get("symptoms");
        Map<String, Object> result = symptomChecker.check(symptoms);
        sendJson(ex, 200, result);
    }

    // GET /api/ai/risk-score/{patientId}
    private void handleRiskScore(HttpExchange ex, String patientId) throws IOException {
        if (patientId == null || patientId.isBlank()) {
            sendError(ex, 400, "Patient ID is required"); return;
        }
        Patient patient = hospital.findPatient(patientId);
        if (patient == null) {
            sendError(ex, 404, "Patient not found"); return;
        }
        Map<String, Object> result = riskScorer.computeRisk(patient.toMap());
        sendJson(ex, 200, result);
    }
}
