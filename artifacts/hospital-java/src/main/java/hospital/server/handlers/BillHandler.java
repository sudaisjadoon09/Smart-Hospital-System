package hospital.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hospital.Hospital;
import hospital.model.Bill;
import hospital.model.Patient;
import hospital.server.BaseHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Handles all /api/bills routes
public class BillHandler extends BaseHandler implements HttpHandler {

    private final Hospital hospital = Hospital.getInstance();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;

        String path   = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();
        String id     = extractId(path, "/api/bills");

        if (id == null || id.isEmpty()) {
            switch (method) {
                case "GET"  -> handleListAll(ex);
                case "POST" -> handleCreate(ex);
                default     -> sendError(ex, 405, "Method not allowed");
            }
        } else {
            switch (method) {
                case "GET"   -> handleGetOne(ex, id);
                case "PATCH" -> handleUpdate(ex, id);
                default      -> sendError(ex, 405, "Method not allowed");
            }
        }
    }

    private void handleListAll(HttpExchange ex) throws IOException {
        String query     = ex.getRequestURI().getQuery();
        String patientId = getParam(query, "patientId");
        String isPaidStr = getParam(query, "isPaid");
        Boolean isPaid   = isPaidStr != null ? Boolean.parseBoolean(isPaidStr) : null;
        List<Bill> bills = hospital.getAllBills(patientId, isPaid);
        sendJson(ex, 200, bills.stream().map(Bill::toMap).collect(Collectors.toList()));
    }

    private void handleGetOne(HttpExchange ex, String id) throws IOException {
        Bill b = hospital.findBill(id);
        if (b == null) { sendError(ex, 404, "Bill not found"); return; }
        sendJson(ex, 200, b.toMap());
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);
        if (!body.containsKey("patientId"))       { sendError(ex, 400, "Missing field: patientId");       return; }
        if (!body.containsKey("consultationFee")) { sendError(ex, 400, "Missing field: consultationFee"); return; }

        Patient patient = hospital.findPatient(body.get("patientId").toString());
        if (patient == null) { sendError(ex, 404, "Patient not found"); return; }

        String bid = hospital.newBillId();
        Bill b = new Bill(
            bid,
            patient.getId(),
            patient.getName(),
            ((Number) body.get("consultationFee")).doubleValue(),
            body.containsKey("medicineCost") ? ((Number) body.get("medicineCost")).doubleValue() : 0.0,
            body.containsKey("otherCharges") ? ((Number) body.get("otherCharges")).doubleValue() : 0.0
        );
        hospital.addBill(b);
        sendJson(ex, 201, b.toMap());
    }

    private void handleUpdate(HttpExchange ex, String id) throws IOException {
        Bill b = hospital.findBill(id);
        if (b == null) { sendError(ex, 404, "Bill not found"); return; }

        Map<String, Object> body = readBody(ex);
        if (body.containsKey("medicineCost")) b.setMedicineCost(((Number) body.get("medicineCost")).doubleValue());
        if (body.containsKey("otherCharges")) b.setOtherCharges(((Number) body.get("otherCharges")).doubleValue());
        if (body.containsKey("isPaid") && Boolean.TRUE.equals(body.get("isPaid"))) b.pay();

        sendJson(ex, 200, b.toMap());
    }
}
