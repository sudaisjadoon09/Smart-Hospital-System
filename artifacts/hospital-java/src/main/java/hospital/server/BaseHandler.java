package hospital.server;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// =====================================================
// BASE HANDLER — Shared utility methods for all routes
// =====================================================
// All route handlers extend this class.
// It provides: JSON reading, JSON writing, CORS headers, error responses.

public abstract class BaseHandler {

    // Gson: converts Java objects to JSON strings
    protected static final Gson GSON = new Gson();

    // ---- Read the request body as a JSON Map ----
    protected Map<String, Object> readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            if (body == null || body.isBlank()) return new HashMap<>();
            // Gson reads JSON string → Java Map
            return GSON.fromJson(body, Map.class);
        }
    }

    // ---- Send a JSON response ----
    protected void sendJson(HttpExchange ex, int statusCode, Object data) throws IOException {
        String json = GSON.toJson(data);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        // Add CORS headers so the frontend (on a different port) can access this API
        ex.getResponseHeaders().add("Content-Type",                 "application/json");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin",  "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PATCH, DELETE, OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        ex.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    // ---- Send a no-content (204) response (used after DELETE) ----
    protected void sendNoContent(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(204, -1);
        ex.getResponseBody().close();
    }

    // ---- Send an error response ----
    protected void sendError(HttpExchange ex, int code, String message) throws IOException {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        sendJson(ex, code, error);
    }

    // ---- Handle CORS preflight (OPTIONS) request ----
    protected boolean handleCors(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.getResponseHeaders().add("Access-Control-Allow-Origin",  "*");
            ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PATCH, DELETE, OPTIONS");
            ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            ex.sendResponseHeaders(204, -1);
            ex.getResponseBody().close();
            return true;  // caller should return
        }
        return false;  // not a CORS request, continue
    }

    // ---- Extract path segment after a base prefix ----
    // e.g. path="/api/patients/P-001", base="/api/patients" → returns "P-001"
    protected String extractId(String path, String base) {
        if (path.length() > base.length()) {
            String rest = path.substring(base.length());
            if (rest.startsWith("/")) rest = rest.substring(1);
            return rest.isBlank() ? null : rest;
        }
        return null;
    }

    // ---- Get a query param from the URL ----
    // e.g. URL: /api/patients?search=Ali  →  getParam(query, "search") = "Ali"
    protected String getParam(String query, String key) {
        if (query == null || query.isBlank()) return null;
        for (String part : query.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
