package hospital.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hospital.Hospital;
import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.server.BaseHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Handles all /api/appointments routes
public class AppointmentHandler extends BaseHandler implements HttpHandler {

    private final Hospital hospital = Hospital.getInstance();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;

        String path   = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();
        String id     = extractId(path, "/api/appointments");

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
        String query     = ex.getRequestURI().getQuery();
        String status    = getParam(query, "status");
        String patientId = getParam(query, "patientId");
        String doctorId  = getParam(query, "doctorId");
        List<Appointment> appointments = hospital.getAllAppointments(status, patientId, doctorId);
        sendJson(ex, 200, appointments.stream().map(Appointment::toMap).collect(Collectors.toList()));
    }

    private void handleGetOne(HttpExchange ex, String id) throws IOException {
        Appointment a = hospital.findAppointment(id);
        if (a == null) { sendError(ex, 404, "Appointment not found"); return; }
        sendJson(ex, 200, a.toMap());
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);
        for (String f : new String[]{"patientId","doctorId","date","time","reason"}) {
            if (!body.containsKey(f)) { sendError(ex, 400, "Missing field: " + f); return; }
        }

        Patient patient = hospital.findPatient(body.get("patientId").toString());
        Doctor  doctor  = hospital.findDoctor(body.get("doctorId").toString());
        if (patient == null) { sendError(ex, 404, "Patient not found"); return; }
        if (doctor  == null) { sendError(ex, 404, "Doctor not found");  return; }

        String aid = hospital.newAppointmentId();
        Appointment a = new Appointment(
            aid,
            patient.getId(),    patient.getName(),
            doctor.getStaffId(), doctor.getName(),
            body.get("date").toString(),
            body.get("time").toString(),
            body.get("reason").toString()
        );
        hospital.addAppointment(a);
        sendJson(ex, 201, a.toMap());
    }

    private void handleUpdate(HttpExchange ex, String id) throws IOException {
        Appointment a = hospital.findAppointment(id);
        if (a == null) { sendError(ex, 404, "Appointment not found"); return; }

        Map<String, Object> body = readBody(ex);

        // Handle status changes
        if (body.containsKey("status")) {
            String newStatus = body.get("status").toString();
            switch (newStatus) {
                case Appointment.STATUS_CONFIRMED -> a.confirm();
                case Appointment.STATUS_CANCELLED -> a.cancel();
                default -> a.setStatus(newStatus);
            }
        }

        // Handle reschedule
        if (body.containsKey("date") && body.containsKey("time")) {
            a.reschedule(body.get("date").toString(), body.get("time").toString());
        } else {
            if (body.containsKey("date")) a.setDate(body.get("date").toString());
            if (body.containsKey("time")) a.setTime(body.get("time").toString());
        }

        sendJson(ex, 200, a.toMap());
    }

    private void handleDelete(HttpExchange ex, String id) throws IOException {
        if (!hospital.deleteAppointment(id)) { sendError(ex, 404, "Appointment not found"); return; }
        sendNoContent(ex);
    }
}
