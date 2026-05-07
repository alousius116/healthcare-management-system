/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;


import java.util.ArrayList;

/**
 *
 * @author ASUS
 */
public class PrescriptionData {
        public static ArrayList<Prescription> prescriptionList = new ArrayList<>();

    // Add prescription
    public static void addPrescription(Prescription p) {
        prescriptionList.add(p);
    }

    // Update status to "Dispensed"
    public static void dispensePrescription(int index) {
        if (index >= 0 && index < prescriptionList.size()) {
            prescriptionList.get(index).setStatus("Dispensed");
        }
    }

    // Clear all prescriptions (optional)
    public static void clearAll() {
        prescriptionList.clear();
    }
     
      
}
