/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package assignmentwork;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class PatientData {
    public static final List<Patient> allPatients = new ArrayList<>();

    private static final Path FILE = resolveFirstExistingOrFirst(
        "assignment/data/patients.txt",
        "data/patients.txt"
    );

    private static final String PD_HEADER =
        "patient_id,full_name,contact,email,gender,disease,assigned_doctor_id,medical_history,address";

    static {
        try { loadFromTxt(); } catch (Throwable ignore) {}
    }

    private PatientData() {}

    /** Preferred read API for callers. */
    public static List<Patient> getAllPatients() { return new ArrayList<>(allPatients); }

    public static synchronized void addPatient(Patient p) {
        if (p == null) return;
        String id = nz(p.getId());
        for (int i = 0; i < allPatients.size(); i++) {
            Patient cur = allPatients.get(i);
            if (cur != null && id.equalsIgnoreCase(nz(cur.getId()))) {
                allPatients.set(i, p);
                try { saveAllTxt(); } catch (IOException ignore) {}
                return;
            }
        }
        allPatients.add(p);
        try { saveAllTxt(); } catch (IOException ignore) {}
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
                try { saveAllTxt(); } catch (IOException ignore) {}
                return;
            }
        }
        allPatients.add(updated);
        try { saveAllTxt(); } catch (IOException ignore) {}
    }

    public static synchronized void saveAllTxt() throws IOException {
        TxtTable.ensure(FILE, PD_HEADER);
        List<String> body = new ArrayList<>(allPatients.size());
        for (Patient p : allPatients) {
            if (p == null) continue;
            body.add(p.toTxtRow());
        }
        TxtTable.overwrite(FILE, PD_HEADER, body);
    }

    /** Load from TXT into memory. */
    public static synchronized void loadFromTxt() {
        allPatients.clear();
        try {
            TxtTable.ensure(FILE, PD_HEADER);
            for (String line : TxtTable.readBody(FILE)) {
                Patient p = Patient.fromTxtRow(line);
                if (p != null) allPatients.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Back-compat alias some code used earlier. */
    public static synchronized void loadAllTxt() { loadFromTxt(); }

    public static synchronized String nextId() {
        int max = 0;
        for (Patient p : allPatients) {
            if (p == null) continue;
            String id = nz(p.getId());
            if (id.matches("P\\d+")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(1)));
                } catch (Exception ignore) {}
            }
        }
        return String.format("P%03d", max + 1);
    }

    // ---------- helpers ----------
    private static String nz(String s) { return (s == null) ? "" : s.trim(); }

    private static Path resolveFirstExistingOrFirst(String... candidates) {
        for (String c : candidates) {
            Path p = Paths.get(c);
            if (Files.exists(p)) return p;
        }
        return Paths.get(candidates[0]);
    }
    public static Patient findByEmailOrContact(String email, String contact) {
    String e = normEmail(email);
    String c = normPhone(contact);
    Patient phoneCandidate = null;

    for (Patient p : getAllPatients()) {
        if (!e.isEmpty() && e.equals(normEmail(p.getEmail()))) {
            return p; // exact email match
        }
        if (!c.isEmpty()) {
            String pc = normPhone(p.getContact());
            if (!pc.isEmpty() && phonesEqual(pc, c)) {
                phoneCandidate = p; // possible phone match
            }
        }
    }
    return phoneCandidate;
}
private static String normEmail(String s) {
    return s == null ? "" : s.trim().toLowerCase();
}

private static String normPhone(String s) {
    if (s == null) return "";
    String digits = s.replaceAll("\\D+", ""); // keep only numbers
    if (digits.startsWith("00")) digits = digits.substring(2);
    return digits;
}

private static boolean phonesEqual(String a, String b) {
    if (a.equals(b)) return true;
    return a.endsWith(b) || b.endsWith(a);
}
public static synchronized void saveAll() throws IOException {
    saveAllTxt();
}

}
