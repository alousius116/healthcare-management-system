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

    // --- TXT row helpers ---
    public String toTxtRow() {
        return String.join(",",
            esc(patientName),
            esc(medicineName),
            esc(dosage),
            esc(status)
        );
    }

    public static Prescription fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = split(line, 4);
        if (p == null) return null;
        return new Prescription(p[0], p[1], p[2], p[3]);
    }

    private static String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private static String[] split(String line, int expected) {
        java.util.List<String> out = new java.util.ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQ) {
                if (ch == '"') {
                    if (i+1 < line.length() && line.charAt(i+1) == '"') { cur.append('"'); i++; }
                    else inQ = false;
                } else cur.append(ch);
            } else {
                if (ch == '"') inQ = true;
                else if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        if (out.size() != expected) return null;
        return out.toArray(new String[0]);
    }
}
