package hospital.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hospital.Hospital;
import hospital.model.Doctor;
import hospital.server.BaseHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Handles all /api/doctors routes
public class DoctorHandler extends BaseHandler implements HttpHandler {

    private final Hospital hospital = Hospital.getInstance();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;

        String path   = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();
        String id     = extractId(path, "/api/doctors");

        if (id == null || id.isEmpty()) {
            switch (method) {
                case "GET"  -> handleListAll(ex);
                case "POST" -> handleCreate(ex);
                default     -> sendError(ex, 405, "Method not allowed");
            }
        } else {
            switch (method) {
                case "GET"    -> handleGetOne(ex, id);
                case "PATCH"  -> handleUpdate(ex, id);
                case "DELETE" -> handleDelete(ex, id);
                default       -> sendError(ex, 405, "Method not allowed");
            }
        }
    }

    private void handleListAll(HttpExchange ex) throws IOException {
        String query          = ex.getRequestURI().getQuery();
        String specialization = getParam(query, "specialization");
        String availableStr   = getParam(query, "available");
        Boolean available     = availableStr != null ? Boolean.parseBoolean(availableStr) : null;
        List<Doctor> doctors  = hospital.getAllDoctors(specialization, available);
        sendJson(ex, 200, doctors.stream().map(Doctor::toMap).collect(Collectors.toList()));
    }

    private void handleGetOne(HttpExchange ex, String id) throws IOException {
        Doctor d = hospital.findDoctor(id);
        if (d == null) { sendError(ex, 404, "Doctor not found"); return; }
        sendJson(ex, 200, d.toMap());
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);
        for (String f : new String[]{"name","age","phone","department","specialization","consultationFee","salary"}) {
            if (!body.containsKey(f)) { sendError(ex, 400, "Missing field: " + f); return; }
        }

        String did = hospital.newDoctorId();
        Doctor d   = new Doctor(
            did,
            body.get("name").toString(),
            ((Number) body.get("age")).intValue(),
            body.get("phone").toString(),
            body.get("department").toString(),
            ((Number) body.get("salary")).doubleValue(),
            body.get("specialization").toString(),
            ((Number) body.get("consultationFee")).doubleValue()
        );
        if (body.containsKey("available")) d.setAvailable((Boolean) body.get("available"));

        hospital.addDoctor(d);
        sendJson(ex, 201, d.toMap());
    }

    private void handleUpdate(HttpExchange ex, String id) throws IOException {
        Doctor d = hospital.findDoctor(id);
        if (d == null) { sendError(ex, 404, "Doctor not found"); return; }

        Map<String, Object> body = readBody(ex);
        if (body.containsKey("name"))            d.setName(body.get("name").toString());
        if (body.containsKey("age"))             d.setAge(((Number) body.get("age")).intValue());
        if (body.containsKey("phone"))           d.setPhone(body.get("phone").toString());
        if (body.containsKey("department"))      d.setDepartment(body.get("department").toString());
        if (body.containsKey("specialization"))  d.setSpecialization(body.get("specialization").toString());
        if (body.containsKey("consultationFee")) d.setConsultationFee(((Number) body.get("consultationFee")).doubleValue());
        if (body.containsKey("available"))       d.setAvailable((Boolean) body.get("available"));

        sendJson(ex, 200, d.toMap());
    }

    private void handleDelete(HttpExchange ex, String id) throws IOException {
        if (!hospital.deleteDoctor(id)) { sendError(ex, 404, "Doctor not found"); return; }
        sendNoContent(ex);
    }
}
