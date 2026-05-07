/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.Objects;

/**
 *
 * @author ASUS
 */


public class MedicalReport {
    // ===== Fields =====
    private final String reportId;     // e.g. R1, R2...
    private final String patientId;    // link to Patient.getId()
    private final String patientName;
    private final String doctorName;
    private final String visitDate;    // yyyy-MM-dd (or free-text)
    private String diagnosis;
    private String notes;
    private String prescription;
    private String followUpDate;       // optional

    /** Header used in the .txt file */
    public static final String TXT_HEADER =
        "report_id,patient_id,patient_name,doctor_name,visit_date,diagnosis,notes,prescription,follow_up_date";

    // ===== Constructors =====
    public MedicalReport(String reportId, String patientId, String patientName,
                         String doctorName, String visitDate,
                         String diagnosis, String notes, String prescription, String followUpDate) {
        this.reportId     = nz(reportId);
        this.patientId    = nz(patientId);
        this.patientName  = nz(patientName);
        this.doctorName   = nz(doctorName);
        this.visitDate    = nz(visitDate);
        this.diagnosis    = nz(diagnosis);
        this.notes        = nz(notes);
        this.prescription = nz(prescription);
        this.followUpDate = nz(followUpDate);
    }

    // ===== Getters =====
    public String getReportId()     { return reportId; }
    public String getPatientId()    { return patientId; }
    public String getPatientName()  { return patientName; }
    public String getDoctorName()   { return doctorName; }
    public String getVisitDate()    { return visitDate; }
    public String getDiagnosis()    { return diagnosis; }
    public String getNotes()        { return notes; }
    public String getPrescription() { return prescription; }
    public String getFollowUpDate() { return followUpDate; }

    // ===== Setters for mutable fields =====
    public void setDiagnosis(String diagnosis)       { this.diagnosis = nz(diagnosis); }
    public void setNotes(String notes)               { this.notes = nz(notes); }
    public void setPrescription(String prescription) { this.prescription = nz(prescription); }
    public void setFollowUpDate(String followUpDate) { this.followUpDate = nz(followUpDate); }

    // ===== TXT row I/O =====
    public String toTxtRow() {
        return String.join(",",
            TxtEsc.escape(reportId),
            TxtEsc.escape(patientId),
            TxtEsc.escape(patientName),
            TxtEsc.escape(doctorName),
            TxtEsc.escape(visitDate),
            TxtEsc.escape(diagnosis),
            TxtEsc.escape(notes),
            TxtEsc.escape(prescription),
            TxtEsc.escape(followUpDate)
        );
    }

    public static MedicalReport fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = TxtEsc.split(line, 9);
        if (p.length < 9) return null;
        return new MedicalReport(
            TxtEsc.unescape(p[0]),
            TxtEsc.unescape(p[1]),
            TxtEsc.unescape(p[2]),
            TxtEsc.unescape(p[3]),
            TxtEsc.unescape(p[4]),
            TxtEsc.unescape(p[5]),
            TxtEsc.unescape(p[6]),
            TxtEsc.unescape(p[7]),
            TxtEsc.unescape(p[8])
        );
    }

    // ===== Helpers =====
    private static String nz(String s) { return (s == null) ? "" : s.trim(); }

    @Override public String toString() {
        return "MedicalReport{" +
            "reportId='" + reportId + '\'' +
            ", patientId='" + patientId + '\'' +
            ", patientName='" + patientName + '\'' +
            ", doctorName='" + doctorName + '\'' +
            ", visitDate='" + visitDate + '\'' +
            ", diagnosis='" + diagnosis + '\'' +
            ", notes='" + notes + '\'' +
            ", prescription='" + prescription + '\'' +
            ", followUpDate='" + followUpDate + '\'' +
            '}';
    }
    @Override public boolean equals(Object o) {
        if (!(o instanceof MedicalReport)) return false;
        return Objects.equals(this.reportId, ((MedicalReport) o).reportId);
    }
    @Override public int hashCode() { return Objects.hash(reportId); }

    /** Quote-safe TXT helpers */
    public static final class TxtEsc {
        public static String escape(String s) {
            if (s == null) return "";
            boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
            String t = s.replace("\"", "\"\"");
            return needQuotes ? ("\"" + t + "\"") : t;
        }
        public static String unescape(String s) {
            if (s == null) return "";
            s = s.trim();
            if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
                s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
            }
            return s;
        }
        /** Split honoring quotes; pads to `expected` columns. */
        public static String[] split(String line, int expected) {
            java.util.List<String> out = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            boolean inQuotes = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inQuotes) {
                    if (c == '"') {
                        if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                        else inQuotes = false;
                    } else cur.append(c);
                } else {
                    if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                    else if (c == '"') inQuotes = true;
                    else cur.append(c);
                }
            }
            out.add(cur.toString());
            while (out.size() < expected) out.add("");
            return out.toArray(new String[0]);
        }
    }
}
