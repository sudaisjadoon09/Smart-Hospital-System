package hospital.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hospital.Hospital;
import hospital.server.BaseHandler;

import java.io.IOException;

// Handles /api/dashboard routes
public class DashboardHandler extends BaseHandler implements HttpHandler {

    private final Hospital hospital = Hospital.getInstance();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;

        String path   = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();

        if (!"GET".equals(method)) { sendError(ex, 405, "Method not allowed"); return; }

        if (path.equals("/api/dashboard/summary")) {
            sendJson(ex, 200, hospital.getDashboardSummary());
        } else if (path.equals("/api/dashboard/recent-activity")) {
            sendJson(ex, 200, hospital.getRecentActivity());
        } else {
            sendError(ex, 404, "Not found");
        }
    }
}
