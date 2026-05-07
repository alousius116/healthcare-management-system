/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public final class DoctorAssignments {
private static final Path PATH = Paths.get("data/doctor_assignments.txt");
    private static final String HEADER = "doctor_id,patient_id";

    private DoctorAssignments() {}

    /** Ensure file and header exist */
    private static void ensureHeader() throws Exception {
        Files.createDirectories(PATH.getParent());
        if (!Files.exists(PATH)) {
            Files.write(PATH, (HEADER + "\n").getBytes(StandardCharsets.UTF_8));
        }
    }

    /** Add one or more patient assignments for a doctor (deduped). */
    public static synchronized void assignMany(String doctorId, String... patientIds) throws Exception {
        if (doctorId == null || doctorId.trim().isEmpty() || patientIds == null || patientIds.length == 0) return;
        ensureHeader();

        List<String> lines = Files.readAllLines(PATH, StandardCharsets.UTF_8);
        Set<String> existing = new HashSet<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] a = parse(lines.get(i));
            if (a.length >= 2) existing.add(key(a[0], a[1]));
        }

        boolean changed = false;
        for (String pid : patientIds) {
            if (pid == null || pid.trim().isEmpty()) continue;
            String k = key(doctorId, pid);
            if (existing.add(k)) {
                lines.add(csv(doctorId, pid));
                changed = true;
            }
        }
        if (changed) {
            Files.write(PATH, lines, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        }
    }

    /** Return patient IDs assigned to this doctor. */
    public static List<String> patientsOf(String doctorId) {
        if (doctorId == null || doctorId.trim().isEmpty()) return Collections.emptyList();
        try {
            ensureHeader();
            List<String> lines = Files.readAllLines(PATH, StandardCharsets.UTF_8);
            List<String> out = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String[] a = parse(lines.get(i));
                if (a.length >= 2 && doctorId.equalsIgnoreCase(a[0].trim())) {
                    out.add(a[1].trim());
                }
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
        // Nice-to-have: keep UI stable by sorting by name (case-insensitive)
        out.sort(Comparator.comparing(
            p -> p.getName() == null ? "" : p.getName(),
            String.CASE_INSENSITIVE_ORDER
        ));
        return out;
    }

    // --- tiny helpers ---
    private static String key(String d, String p){ return (d.trim()+"|"+p.trim()).toLowerCase(); }

    private static String csv(String... parts){
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i>0) sb.append(',');
            sb.append(esc(parts[i]));
        }
        return sb.toString();
    }

    private static String esc(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    /** Minimal CSV parse that respects quotes and commas. */
    private static String[] parse(String line){
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inq = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inq) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inq = false;
                } else cur.append(c);
            } else {
                if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                else if (c == '"') { inq = true; }
                else cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
