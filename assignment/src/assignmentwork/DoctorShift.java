/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DoctorShift {
    private final String doctorId;
    private final String doctorName;
    private final String date;       // YYYY-MM-DD
    private final String shiftType;  // Morning/Afternoon/Night/Late Night
    private final String startTime;  // HH:mm
    private final String endTime;    // HH:mm

    public DoctorShift(String doctorId, String doctorName, String date,
                       String shiftType, String startTime, String endTime) {
        this.doctorId = nz(doctorId);
        this.doctorName = nz(doctorName);
        this.date = nz(date);
        this.shiftType = nz(shiftType);
        this.startTime = nz(startTime);
        this.endTime = nz(endTime);
    }

    public String getDoctorId()   { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getDate()       { return date; }
    public String getShiftType()  { return shiftType; }
    public String getStartTime()  { return startTime; }
    public String getEndTime()    { return endTime; }

    // --- CSV helpers ---
    public String toTxtRow() {
        return joinCsv(new String[]{
            doctorId,
            csvEscape(doctorName),
            date,
            shiftType,
            startTime,
            endTime
        });
    }

    public static DoctorShift fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = splitCsvLine(line);
        if (p.length < 6) return null;
        return new DoctorShift(
            nz(p[0]), nz(p[1]), nz(p[2]), nz(p[3]), nz(p[4]), nz(p[5])
        );
    }

    private static String nz(String s){ return s == null ? "" : s.trim(); }

    private static String csvEscape(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }

    private static String joinCsv(String[] parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String s = parts[i] == null ? "" : parts[i];
            if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
                s = "\"" + s.replace("\"", "\"\"") + "\"";
            }
            if (i > 0) sb.append(',');
            sb.append(s);
        }
        return sb.toString();
    }

    private static String[] splitCsvLine(String line) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '\"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    cur.append('\"'); i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
