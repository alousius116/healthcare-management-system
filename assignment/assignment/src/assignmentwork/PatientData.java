/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class PatientData {
/** Central in-memory store (read/write via provided helpers). */
    public static final List<Patient> allPatients = new ArrayList<>();

    // CSV location + header
    private static final String PD_CSV    = "data/patients.txt";
    private static final String PD_HEADER =
            "patient_id,full_name,contact,email,gender,disease,assigned_doctor_id,notes";

    static {
        // Load once at class init so tables have data without you calling load manually.
        try { loadFromCsv(); } catch (Throwable ignore) {}
    }

    private PatientData() {}

    /* ========================= Public API used by your screens ========================= */

    public static List<Patient> getAllPatients() { return allPatients; }

    public static synchronized void addPatient(Patient p) {
        if (p == null) return;
        // replace if same id already exists
        for (int i = 0; i < allPatients.size(); i++) {
            Patient cur = allPatients.get(i);
            if (cur != null && nz(cur.getId()).equalsIgnoreCase(nz(p.getId()))) {
                allPatients.set(i, p);
                try { saveAll(); } catch (IOException ignore) {}
                return;
            }
        }
        allPatients.add(p);
        try { saveAll(); } catch (IOException ignore) {}
    }

    public static Patient findById(String id) {
        String t = nz(id);
        if (t.isEmpty()) return null;
        for (Patient p : allPatients) {
            if (p != null && t.equalsIgnoreCase(nz(p.getId()))) return p;
        }
        return null;
    }

    public static synchronized void updatePatient(Patient updated) {
        if (updated == null) return;
        String id = nz(updated.getId());
        for (int i = 0; i < allPatients.size(); i++) {
            Patient cur = allPatients.get(i);
            if (cur != null && id.equalsIgnoreCase(nz(cur.getId()))) {
                allPatients.set(i, updated);
                try { saveAll(); } catch (IOException ignore) {}
                return;
            }
        }
        // if not found, add
        allPatients.add(updated);
        try { saveAll(); } catch (IOException ignore) {}
    }

    /** Persist everything to CSV. */
    public static synchronized void saveAll() throws IOException {
        ensurePatientFile(); // ensures dir + file (with header) exist
        try (BufferedWriter bw = Files.newBufferedWriter(
                Paths.get(PD_CSV),
                StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
             PrintWriter pw = new PrintWriter(bw)) {

            pw.println(PD_HEADER);
            for (Patient p : allPatients) {
                if (p == null) continue;
                pw.println(toCsvLine(p));
            }
        }
    }

    /** Load all patients from CSV (clears current memory then fills it). */
    public static synchronized void loadFromCsv() {
        allPatients.clear();
        try {
            ensurePatientFile();

            try (BufferedReader br = Files.newBufferedReader(Paths.get(PD_CSV), StandardCharsets.UTF_8)) {
                String first = br.readLine();
                if (first == null) return;
                String[] head = parseCsvLine(first);

                boolean hasHeader = looksLikePatientHeader(head);

                // Column map (support common aliases)
                int iId   = hasHeader ? hIdx(head,"patient_id","id")             : 0;
                int iName = hasHeader ? hIdx(head,"full_name","name")            : 1;
                int iCon  = hasHeader ? hIdx(head,"contact","phone")             : 2;
                int iMail = hasHeader ? hIdx(head,"email")                       : 3;
                int iGen  = hasHeader ? hIdx(head,"gender","sex")                : 4;
                int iDis  = hasHeader ? hIdx(head,"disease","diagnosis")         : 5;
                int iDoc  = hasHeader ? hIdx(head,"assigned_doctor_id","doctor_id","doctor") : 6;
                int iNote = hasHeader ? hIdx(head,"notes","remarks","extra")     : 7;

                if (!hasHeader) {
                    addPatientRow(head, iId,iName,iCon,iMail,iGen,iDis,iDoc,iNote);
                }

                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] a = parseCsvLine(line);
                    addPatientRow(a, iId,iName,iCon,iMail,iGen,iDis,iDoc,iNote);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Generate the next patient id like P001, P002 ... (based on current memory). */
    public static synchronized String nextId() {
        int max = 0;
        for (Patient p : allPatients) {
            if (p == null) continue;
            String id = nz(p.getId());
            if (id.matches("P\\d+")) {
                try { max = Math.max(max, Integer.parseInt(id.substring(1))); } catch (Exception ignore) {}
            }
        }
        return String.format("P%03d", max + 1);
    }

    /* ========================= Internals ========================= */

    private static void addPatientRow(String[] a,
                                      int iId,int iName,int iCon,int iMail,int iGen,int iDis,int iDoc,int iNote) {
        String id    = val(a, iId);
        String name  = val(a, iName);
        String con   = val(a, iCon);
        String email = val(a, iMail);
        String gen   = val(a, iGen); if (gen.isEmpty()) gen = "Unknown";
        String dis   = val(a, iDis); if (dis.isEmpty()) dis = "-";
        String doc   = val(a, iDoc);
        String notes = val(a, iNote);

        Patient p = new Patient(id, name, con, email, gen, dis, doc, notes);
        allPatients.add(p);
    }

    private static void ensurePatientFile() throws IOException {
        Path p = Paths.get(PD_CSV);
        Path dir = p.getParent();
        if (dir != null && !Files.exists(dir)) Files.createDirectories(dir);
        if (!Files.exists(p)) {
            Files.write(p, (PD_HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
        }
    }

private static String toCsvLine(Patient p) {
    return String.join(",",
            esc(nz(p.getId())),
            esc(nz(p.getName())),
            esc(nz(p.getContact())),
            esc(nz(p.getEmail())),
            esc(nz(p.getGender())),
            esc(nz(p.getDisease())),
            esc(nz(p.getAssignedDoctorId())),
            esc(notesOf(p))   // <-- use reflection-safe getter
    );
}
/** Try to read a “notes”-like property without requiring a specific getter to exist. */
private static String notesOf(Patient p) {
    if (p == null) return "";
    String[] candidates = { "getNotes", "getNote", "getRemark", "getRemarks", "getExtra", "getAdditionalInfo" };
    for (String mName : candidates) {
        try {
            java.lang.reflect.Method m = p.getClass().getMethod(mName);
            Object v = m.invoke(p);
            if (v != null) return v.toString().trim();
        } catch (Exception ignore) { /* try next name */ }
    }
    return "";
}


    // --- small CSV/header helpers ---
    private static boolean looksLikePatientHeader(String[] a) {
        if (a == null) return false;
        for (String s : a) {
            String t = nz(s).toLowerCase();
            if (t.equals("patient_id") || t.equals("gender") || t.equals("disease")) return true;
        }
        return false;
    }
    private static int hIdx(String[] h, String... names){
        if (h == null) return -1;
        for (int i = 0; i < h.length; i++) {
            String t = nz(h[i]).toLowerCase();
            for (String n : names) if (t.equals(n.toLowerCase())) return i;
        }
        return -1;
    }
    private static String[] parseCsvLine(String line){
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (q) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else q = false;
                } else cur.append(c);
            } else {
                if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                else if (c == '"') { q = true; }
                else cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
    private static String val(String[] a,int i){ return (i>=0 && i<a.length) ? nz(a[i]) : ""; }
    private static String nz(String s){ return (s == null) ? "" : s.trim(); }
    private static String esc(String s){
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"","\"\"") + "\"";
        }
        return s;
    }
    // In PatientData.java
public static Patient findByEmailOrContact(String email, String contact) {
    String e = normEmail(email);
    String c = normPhone(contact);

    Patient phoneCandidate = null;

    for (Patient p : getAllPatients()) {
        // Prefer exact email match
        if (!e.isEmpty() && e.equals(normEmail(p.getEmail()))) {
            return p;
        }
        // Otherwise remember a phone match (fallback if no email match)
        if (!c.isEmpty()) {
            String pc = normPhone(p.getContact());
            if (!pc.isEmpty() && phonesEqual(pc, c)) {
                phoneCandidate = p;
            }
        }
    }
    return phoneCandidate; // may be null if nothing matched
}

/* ---------- helpers (keep them private inside PatientData) ---------- */
private static String normEmail(String s) {
    return s == null ? "" : s.trim().toLowerCase();
}

private static String normPhone(String s) {
    if (s == null) return "";
    // keep digits only
    String digits = s.replaceAll("\\D+", "");
    // drop leading 00 / + (eg +60) to be more tolerant; optional, tweak as you like
    if (digits.startsWith("00")) digits = digits.substring(2);
    return digits;
}

private static boolean phonesEqual(String a, String b) {
    // compare digits-only; allow suffix match to tolerate missing country code
    if (a.equals(b)) return true;
    // if different lengths, allow "endsWith" on the longer one (e.g., 0123456789 vs 3456789)
    return a.endsWith(b) || b.endsWith(a);
}

}

    

