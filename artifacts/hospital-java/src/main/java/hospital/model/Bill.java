package hospital.model;

import java.util.HashMap;
import java.util.Map;

// =====================================================
// OOP CONCEPT: ENCAPSULATION
// =====================================================
// Bill stores financial info for a patient's hospital visit.
// It calculates the total automatically.

public class Bill {

    private String  billId;
    private String  patientId;
    private String  patientName;
    private double  consultationFee;
    private double  medicineCost;
    private double  otherCharges;
    private boolean isPaid;

    // CONSTRUCTOR
    public Bill(String billId, String patientId, String patientName,
                double consultationFee) {
        this.billId          = billId;
        this.patientId       = patientId;
        this.patientName     = patientName;
        this.consultationFee = consultationFee;
        this.medicineCost    = 0.0;
        this.otherCharges    = 0.0;
        this.isPaid          = false;
    }

    // Overloaded constructor with all charges
    public Bill(String billId, String patientId, String patientName,
                double consultationFee, double medicineCost, double otherCharges) {
        this(billId, patientId, patientName, consultationFee);
        this.medicineCost = medicineCost;
        this.otherCharges = otherCharges;
    }

    // Calculate total — no need to store it, compute it on demand
    public double getTotal() {
        return consultationFee + medicineCost + otherCharges;
    }

    // Mark as paid
    public void pay() {
        isPaid = true;
        System.out.println("Bill " + billId + " PAID. Total: Rs. " + getTotal());
    }

    // Print bill like a real receipt
    public void showBill() {
        System.out.println("========= HOSPITAL BILL =========");
        System.out.println("Bill ID         : " + billId);
        System.out.println("Patient         : " + patientName);
        System.out.println("---------------------------------");
        System.out.println("Consultation Fee: Rs. " + consultationFee);
        System.out.println("Medicine Cost   : Rs. " + medicineCost);
        System.out.println("Other Charges   : Rs. " + otherCharges);
        System.out.println("---------------------------------");
        System.out.println("TOTAL           : Rs. " + getTotal());
        System.out.println("Status          : " + (isPaid ? "PAID" : "UNPAID"));
        System.out.println("=================================");
    }

    // GETTERS
    public String  getBillId()     { return billId;     }
    public String  getPatientId()  { return patientId;  }
    public boolean isPaid()        { return isPaid;     }

    // SETTERS
    public void setMedicineCost(double cost)    { this.medicineCost = cost;    }
    public void setOtherCharges(double charges) { this.otherCharges = charges; }
    public void setPaid(boolean paid)           { this.isPaid       = paid;    }

    // Convert to Map for JSON API response
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id",              billId);
        map.put("patientId",       patientId);
        map.put("patientName",     patientName);
        map.put("consultationFee", consultationFee);
        map.put("medicineCost",    medicineCost);
        map.put("otherCharges",    otherCharges);
        map.put("total",           getTotal());
        map.put("isPaid",          isPaid);
        return map;
    }
}
