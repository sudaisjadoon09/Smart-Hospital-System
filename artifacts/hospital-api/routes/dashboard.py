from flask import Blueprint, jsonify
from models.hospital import Hospital

dashboard_bp = Blueprint("dashboard", __name__)

def hospital():
    return Hospital.get_instance()

@dashboard_bp.route("/dashboard/summary", methods=["GET"])
def get_summary():
    """Dashboard summary stats."""
    summary = hospital().get_dashboard_summary()
    return jsonify(summary)

@dashboard_bp.route("/dashboard/recent-activity", methods=["GET"])
def get_recent_activity():
    """Recent activity feed."""
    activity = hospital().get_recent_activity()
    return jsonify(activity)
