package hospital.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hospital.Hospital;
import hospital.model.Patient;
import hospital.server.BaseHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Handles all /api/patients routes
public class PatientHandler extends BaseHandler implements HttpHandler {

    private final Hospital hospital = Hospital.getInstance();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;

        String path   = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();
        String id     = extractId(path, "/api/patients");

        if (id == null || id.isEmpty()) {
            // Routes: GET /api/patients  or  POST /api/patients
            switch (method) {
                case "GET"  -> handleListAll(ex);
                case "POST" -> handleCreate(ex);
                default     -> sendError(ex, 405, "Method not allowed");
            }
        } else {
            // Routes: GET/PATCH/DELETE /api/patients/{id}
            switch (method) {
                case "GET"    -> handleGetOne(ex, id);
                case "PATCH"  -> handleUpdate(ex, id);
                case "DELETE" -> handleDelete(ex, id);
                default       -> sendError(ex, 405, "Method not allowed");
            }
        }
    }

    // GET /api/patients  (with optional ?search= and ?disease= filters)
    private void handleListAll(HttpExchange ex) throws IOException {
        String query    = ex.getRequestURI().getQuery();
        String search   = getParam(query, "search");
        String disease  = getParam(query, "disease");
        List<Patient> patients = hospital.getAllPatients(search, disease);
        sendJson(ex, 200, patients.stream().map(Patient::toMap).collect(Collectors.toList()));
    }

    // GET /api/patients/{id}
    private void handleGetOne(HttpExchange ex, String id) throws IOException {
        Patient p = hospital.findPatient(id);
        if (p == null) { sendError(ex, 404, "Patient not found"); return; }
        sendJson(ex, 200, p.toMap());
    }

    // POST /api/patients
    private void handleCreate(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);

        // Validate required fields
        for (String field : new String[]{"name", "age", "phone", "disease", "bloodGroup"}) {
            if (!body.containsKey(field)) { sendError(ex, 400, "Missing field: " + field); return; }
        }

        String pid = hospital.newPatientId();
        Patient p  = new Patient(
            pid,
            body.get("name").toString(),
            ((Number) body.get("age")).intValue(),
            body.get("phone").toString(),
            body.get("bloodGroup").toString()
        );
        p.setDisease(body.get("disease").toString());
        if (body.get("assignedDoctorId") != null) p.setAssignedDoctorId(body.get("assignedDoctorId").toString());
        if (body.get("notes")            != null) p.setNotes(body.get("notes").toString());

        hospital.addPatient(p);
        sendJson(ex, 201, p.toMap());
    }

    // PATCH /api/patients/{id}
    private void handleUpdate(HttpExchange ex, String id) throws IOException {
        Patient p = hospital.findPatient(id);
        if (p == null) { sendError(ex, 404, "Patient not found"); return; }

        Map<String, Object> body = readBody(ex);
        if (body.containsKey("name"))             p.setName(body.get("name").toString());
        if (body.containsKey("age"))              p.setAge(((Number) body.get("age")).intValue());
        if (body.containsKey("phone"))            p.setPhone(body.get("phone").toString());
        if (body.containsKey("disease"))          p.setDisease(body.get("disease").toString());
        if (body.containsKey("status"))           p.setStatus(body.get("status").toString());
        if (body.containsKey("assignedDoctorId")) p.setAssignedDoctorId(
                body.get("assignedDoctorId") != null ? body.get("assignedDoctorId").toString() : null);
        if (body.containsKey("notes"))            p.setNotes(
                body.get("notes") != null ? body.get("notes").toString() : null);

        sendJson(ex, 200, p.toMap());
    }

    // DELETE /api/patients/{id}
    private void handleDelete(HttpExchange ex, String id) throws IOException {
        boolean deleted = hospital.deletePatient(id);
        if (!deleted) { sendError(ex, 404, "Patient not found"); return; }
        sendNoContent(ex);
    }
}
