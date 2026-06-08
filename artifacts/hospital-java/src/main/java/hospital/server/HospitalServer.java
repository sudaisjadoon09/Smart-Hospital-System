package hospital.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import hospital.server.handlers.*;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

// =====================================================
// HOSPITAL SERVER — Java HTTP Server Entry Point
// =====================================================
// This is where the Java program starts (main method).
// It creates an HTTP server and registers all API routes.
//
// We use Java's built-in HttpServer (no external framework needed!).
// Routes are registered as "contexts" — each context handles
// all requests that start with that path.

public class HospitalServer {

    public static void main(String[] args) throws IOException {

        // Read PORT from environment variable (Replit sets this automatically)
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

        // Create the HTTP server bound to the given port
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // ---- Register all API route handlers ----
        // Each handler class handles all requests matching that path prefix.

        PatientHandler     patientHandler     = new PatientHandler();
        DoctorHandler      doctorHandler      = new DoctorHandler();
        AppointmentHandler appointmentHandler = new AppointmentHandler();
        BillHandler        billHandler        = new BillHandler();
        AiHandler          aiHandler          = new AiHandler();
        DashboardHandler   dashboardHandler   = new DashboardHandler();

        // Register route contexts
        server.createContext("/api/patients",                    patientHandler);
        server.createContext("/api/doctors",                     doctorHandler);
        server.createContext("/api/appointments",                appointmentHandler);
        server.createContext("/api/bills",                       billHandler);
        server.createContext("/api/ai",                          aiHandler);
        server.createContext("/api/dashboard",                   dashboardHandler);

        // Health check endpoint
        server.createContext("/api/healthz", (HttpExchange ex) -> {
            byte[] body = "{\"status\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type",                "application/json");
            ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            ex.sendResponseHeaders(200, body.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(body); }
        });

        // Use a thread pool so multiple requests can be handled at the same time
        server.setExecutor(Executors.newFixedThreadPool(10));

        // Start the server!
        server.start();

        System.out.println("=========================================");
        System.out.println("  SMART HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("  Java Backend Running on Port: " + port);
        System.out.println("  Health: http://localhost:" + port + "/api/healthz");
        System.out.println("=========================================");
    }
}
