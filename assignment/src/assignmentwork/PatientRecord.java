/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class PatientRecord {
    private String appointmentId;
    private String fullName;
    private String gender;
    private String region;
    private String disease;
    private String notes;

    public PatientRecord(String appointmentId, String fullName, String gender, String region, String disease, String notes) {
        this.appointmentId = appointmentId;
        this.fullName = fullName;
        this.gender = gender;
        this.region = region;
        this.disease = disease;
        this.notes = notes;
    }

    // getters
    public String getAppointmentId() { return appointmentId; }
    public String getFullName()      { return fullName; }
    public String getGender()        { return gender; }
    public String getRegion()        { return region; }
    public String getDisease()       { return disease; }
    public String getNotes()         { return notes; }

    // setters
    public void setGender(String gender)   { this.gender = gender; }
    public void setRegion(String region)   { this.region = region; }
    public void setDisease(String disease) { this.disease = disease; }
    public void setNotes(String notes)     { this.notes = notes; }

    // ---------- TXT row helpers ----------
    public String toTxtRow() {
        return String.join(",",
            esc(appointmentId),
            esc(fullName),
            esc(gender),
            esc(region),
            esc(disease),
            esc(notes)
        );
    }

    public static PatientRecord fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = split(line, 6);
        if (p == null) return null;
        return new PatientRecord(p[0], p[1], p[2], p[3], p[4], p[5]);
    }

    private static String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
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
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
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
