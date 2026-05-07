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
    private final String visitDate;    // yyyy-MM-dd (or free-text if you prefer)
    private String diagnosis;
    private String notes;
    private String prescription;
    private String followUpDate;       // optional

    // Optional: CSV header for file creation
    public static final String CSV_HEADER =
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
    public void setDiagnosis(String diagnosis)         { this.diagnosis = nz(diagnosis); }
    public void setNotes(String notes)                 { this.notes = nz(notes); }
    public void setPrescription(String prescription)   { this.prescription = nz(prescription); }
    public void setFollowUpDate(String followUpDate)   { this.followUpDate = nz(followUpDate); }

    // ===== CSV I/O =====
    /** CSV row format:
     * report_id,patient_id,patient_name,doctor_name,visit_date,diagnosis,notes,prescription,follow_up_date
     */
    public String toCsvLine() {
        return String.join(",",
                Csv.escape(reportId),
                Csv.escape(patientId),
                Csv.escape(patientName),
                Csv.escape(doctorName),
                Csv.escape(visitDate),
                Csv.escape(diagnosis),
                Csv.escape(notes),
                Csv.escape(prescription),
                Csv.escape(followUpDate)
        );
    }

    public static MedicalReport fromCsvLine(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        // Expect 9 columns (pad if fewer)
        String[] p = Csv.split(line, 9);
        if (p.length < 9) return null;

        return new MedicalReport(
                Csv.unescape(p[0]),
                Csv.unescape(p[1]),
                Csv.unescape(p[2]),
                Csv.unescape(p[3]),
                Csv.unescape(p[4]),
                Csv.unescape(p[5]),
                Csv.unescape(p[6]),
                Csv.unescape(p[7]),
                Csv.unescape(p[8])
        );
    }

    // ===== Helpers =====
    private static String nz(String s) { return (s == null) ? "" : s; }

    @Override
    public String toString() {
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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof MedicalReport)) return false;
        MedicalReport mr = (MedicalReport) o;
        // Typically reportId is unique
        return Objects.equals(this.reportId, mr.reportId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportId);
    }

    // ===== Minimal CSV helper (quote-safe) =====
    public static final class Csv {
        /** Escape field for CSV (quotes doubled, field wrapped if needed). */
        public static String escape(String s) {
            if (s == null) return "";
            boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
            String t = s.replace("\"", "\"\"");
            return needQuotes ? ("\"" + t + "\"") : t;
        }

        /** Unescape a field that may be quoted and may contain doubled quotes. */
        public static String unescape(String s) {
            if (s == null) return "";
            s = s.trim();
            if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
                s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
            }
            return s;
        }

        /** Split a CSV line into fields, honoring quotes; pads to `expected` columns. */
        public static String[] split(String line, int expected) {
            java.util.List<String> out = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            boolean inQuotes = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inQuotes) {
                    if (c == '"') {
                        if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                            cur.append('"'); // doubled quote
                            i++;
                        } else {
                            inQuotes = false;
                        }
                    } else {
                        cur.append(c);
                    }
                } else {
                    if (c == ',') {
                        out.add(cur.toString());
                        cur.setLength(0);
                    } else if (c == '"') {
                        inQuotes = true;
                    } else {
                        cur.append(c);
                    }
                }
            }
            out.add(cur.toString());
            while (out.size() < expected) out.add("");
            return out.toArray(new String[0]);
        }
    }
}
