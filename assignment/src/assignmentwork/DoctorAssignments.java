/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import assignmentwork.TxtTable;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public final class DoctorAssignments {
    private static final Path FILE = Paths.get("assignment/data/doctor_assignments.txt");
    private static final String HEADER = "doctor_id,patient_id";

    private DoctorAssignments() {}

    /** Add one or more patient assignments for a doctor (deduped). */
    public static synchronized void assignMany(String doctorId, String... patientIds) throws Exception {
        if (doctorId == null || doctorId.trim().isEmpty() || patientIds == null || patientIds.length == 0) return;

        TxtTable.ensure(FILE, HEADER);
        // Load current body (no header)
        List<String> body = new ArrayList<>(TxtTable.readBody(FILE));

        // Build a set of existing pairs (doctor|patient) to dedupe
        Set<String> existing = new HashSet<>();
        for (String line : body) {
            String[] a = split(line, 2);
            if (a != null) existing.add(key(a[0], a[1]));
        }

        boolean changed = false;
        for (String pid : patientIds) {
            if (pid == null || pid.trim().isEmpty()) continue;
            String k = key(doctorId, pid);
            if (existing.add(k)) {
                body.add(join(doctorId, pid));
                changed = true;
            }
        }
        if (changed) TxtTable.overwrite(FILE, HEADER, body); // atomic write
    }

    /** Return patient IDs assigned to this doctor. */
    public static List<String> patientsOf(String doctorId) {
        if (doctorId == null || doctorId.trim().isEmpty()) return Collections.emptyList();
        try {
            TxtTable.ensure(FILE, HEADER);
            List<String> out = new ArrayList<>();
            for (String line : TxtTable.readBody(FILE)) {
                String[] a = split(line, 2);
                if (a != null && doctorId.equalsIgnoreCase(a[0].trim())) out.add(a[1].trim());
            }
            return out.stream().distinct().collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** Convenience: return full Patient objects assigned to this doctor. */
    public static List<Patient> getPatientsFor(String doctorId) {
        List<String> ids = patientsOf(doctorId);
        if (ids.isEmpty()) return Collections.emptyList();

        List<Patient> out = new ArrayList<>();
        for (String pid : ids) {
            Patient p = PatientData.findById(pid);
            if (p != null) out.add(p);
        }
        out.sort(Comparator.comparing(
                p -> p.getName() == null ? "" : p.getName(),
                String.CASE_INSENSITIVE_ORDER
        ));
        return out;
    }

    // --- tiny TXT helpers ---
    private static String key(String d, String p){ return (d.trim()+"|"+p.trim()).toLowerCase(); }

    private static String join(String... parts){
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<parts.length;i++){
            if (i>0) sb.append(',');
            sb.append(esc(parts[i]));
        }
        return sb.toString();
    }
    private static String esc(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }
    /** Quote-aware split; returns null if count mismatches. */
    private static String[] split(String line, int expected){
        if (line == null) return null;
        List<String> out = new ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean inq=false;
        for (int i=0;i<line.length();i++){
            char c=line.charAt(i);
            if (inq){
                if (c=='"'){
                    if (i+1<line.length() && line.charAt(i+1)=='"'){ cur.append('"'); i++; }
                    else inq=false;
                } else cur.append(c);
            } else {
                if (c==','){ out.add(cur.toString()); cur.setLength(0); }
                else if (c=='"'){ inq=true; }
                else cur.append(c);
            }
        }
        out.add(cur.toString());
        if (out.size()!=expected) return null;
        return out.toArray(new String[0]);
    }
}
