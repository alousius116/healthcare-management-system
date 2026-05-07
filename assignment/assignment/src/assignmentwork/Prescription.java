/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.Date;

/**
 *
 * @author ASUS
 */
public class Prescription {
        private String patientName;
    private String medicineName;
    private String dosage;
    private String status; // "Pending" or "Dispensed"

    public Prescription(String patientName, String medicineName, String dosage, String status) {
        this.patientName = patientName;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.status = status;
    }

    // Getters
    public String getPatientName() { return patientName; }
    public String getMedicineName() { return medicineName; }
    public String getDosage() { return dosage; }
    public String getStatus() { return status; }

    // Setters
    public void setStatus(String status) { this.status = status; }
}
