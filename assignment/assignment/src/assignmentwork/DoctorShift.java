/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.Objects;
import java.util.Objects;
/**
 *
 * @author ASUS
 */
public class DoctorShift {



    private String doctorId;
    private String doctorName;
    private String date;       // YYYY-MM-DD
    private String shiftType;  // "Morning", "Afternoon", "Night", "Late Night"
    private String startTime;  // HH:mm
    private String endTime;    // HH:mm

    public DoctorShift() {}

    // Back-compat (old 4-arg order you showed earlier)
    public DoctorShift(String doctorId, String doctorName, String shiftType, String date) {
        this(doctorId, doctorName, date, shiftType, "", "");
    }

    // ✅ Main constructor used by AssignDoctortoShift (6 args)
    public DoctorShift(String doctorId, String doctorName, String date,
                       String shiftType, String startTime, String endTime) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.date = date;
        this.shiftType = shiftType;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters / Setters
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getShiftType() { return shiftType; }
    public void setShiftType(String shiftType) { this.shiftType = shiftType; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    /** CSV format (new): doctorId,doctorName,date,shiftType,startTime,endTime */
    public String toCsvLine() {
        return String.join(",",
                nz(doctorId),
                escape(doctorName),
                nz(date),
                nz(shiftType),
                nz(startTime),
                nz(endTime));
    }

    public static DoctorShift fromCsvLine(String line) {
        if (line == null || line.trim().isEmpty()) return null;

        // naive CSV split (supports quoted doctorName)
        // first split by commas, keeping empties
        String[] p = splitCsv(line);

        // Accept both new (6 cols) and old (4 cols) formats
        if (p.length >= 6) {
            return new DoctorShift(
                    ud(p[0]),
                    unescape(ud(p[1])),
                    ud(p[2]),
                    ud(p[3]),
                    ud(p[4]),
                    ud(p[5])
            );
        } else if (p.length >= 4) { // legacy
            return new DoctorShift(
                    ud(p[0]),
                    unescape(ud(p[1])),
                    ud(p[3]),  // date
                    ud(p[2])   // shiftType
            );
        }
        return null;
    }

    // ---- helpers ----
    private static String nz(String s) { return s == null ? "" : s; }
    private static String ud(String s) { return s == null ? "" : s.trim(); }

    // very light escaping for commas/quotes in names
    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String unescape(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    // Minimal CSV splitter that respects quotes for a single quoted field
    private static String[] splitCsv(String line) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++; // skip escaped quote
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(ch);
                }
            } else {
                if (ch == ',') {
                    out.add(cur.toString());
                    cur.setLength(0);
                } else if (ch == '"') {
                    inQuotes = true;
                } else {
                    cur.append(ch);
                }
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DoctorShift)) return false;
        DoctorShift other = (DoctorShift) o;
        return Objects.equals(doctorId, other.doctorId)
                && Objects.equals(date, other.date)
                && Objects.equals(shiftType, other.shiftType)
                && Objects.equals(startTime, other.startTime)
                && Objects.equals(endTime, other.endTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(doctorId, date, shiftType, startTime, endTime);
    }
}


