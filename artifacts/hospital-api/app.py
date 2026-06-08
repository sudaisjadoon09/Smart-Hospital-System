"""
=====================================================
SMART HOSPITAL MANAGEMENT SYSTEM — Python Flask Backend
=====================================================

OOP Concepts used in this project:
  - Encapsulation: All model classes (Patient, Doctor, etc.)
  - Inheritance: Person → Staff → Doctor
  - Polymorphism: get_info() overridden in each class
  - Singleton Pattern: Hospital class (only one instance)

AI Features:
  - Symptom Checker: Expert system / rule-based AI
  - Risk Scorer: Weighted scoring model

This is the main application entry point.
It registers all route blueprints (like URL controllers).
"""

import os
import sys

# Make sure Python can find our modules
sys.path.insert(0, os.path.dirname(__file__))

from flask import Flask, jsonify
from flask_cors import CORS

# Import all route blueprints
from routes.patients import patients_bp
from routes.doctors import doctors_bp
from routes.appointments import appointments_bp
from routes.bills import bills_bp
from routes.ai_routes import ai_bp
from routes.dashboard import dashboard_bp

def create_app():
    """Factory function that creates the Flask app."""
    app = Flask(__name__)

    # Allow cross-origin requests (needed when frontend and backend are on different ports)
    CORS(app)

    # Base path prefix — all routes live under /api
    BASE_PATH = "/api"

    # Register all blueprints with the /api prefix
    app.register_blueprint(patients_bp,    url_prefix=BASE_PATH)
    app.register_blueprint(doctors_bp,     url_prefix=BASE_PATH)
    app.register_blueprint(appointments_bp, url_prefix=BASE_PATH)
    app.register_blueprint(bills_bp,       url_prefix=BASE_PATH)
    app.register_blueprint(ai_bp,          url_prefix=BASE_PATH)
    app.register_blueprint(dashboard_bp,   url_prefix=BASE_PATH)

    # Health check endpoint
    @app.route(f"{BASE_PATH}/healthz")
    def health():
        return jsonify({"status": "ok"})

    # 404 handler
    @app.errorhandler(404)
    def not_found(e):
        return jsonify({"error": "Not found"}), 404

    # 500 handler
    @app.errorhandler(500)
    def server_error(e):
        return jsonify({"error": "Internal server error"}), 500

    return app


if __name__ == "__main__":
    # Read the PORT from environment (Replit assigns it automatically)
    port = int(os.environ.get("PORT", 5000))

    app = create_app()
    print(f"Hospital API Server running on port {port}")
    print(f"Health check: http://localhost:{port}/api/healthz")

    # debug=False in production, debug=True shows error details during development
    app.run(host="0.0.0.0", port=port, debug=True)
