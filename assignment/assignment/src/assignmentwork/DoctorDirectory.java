package assignmentwork;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Yumi
 */
public class DoctorDirectory {
public static final Path CSV = Paths.get("data/doctors.txt");

    public static final class Doctor {
        public final String id, username, name, department;
        public Doctor(String id, String username, String name, String department) {
            this.id = id; this.username = username; this.name = name; this.department = department;
        }
        @Override public String toString() { return name; }
    }

    private static Map<String, List<Doctor>> byDept = null;

    /** Force reload from CSV (optional; auto-loads on first use). */
    public static synchronized void reload() {
        byDept = new LinkedHashMap<>();
        if (!Files.exists(CSV)) return;

        try (BufferedReader br = Files.newBufferedReader(CSV, StandardCharsets.UTF_8)) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (first && line.toLowerCase().startsWith("id,")) { first = false; continue; }
                first = false;

                String[] p = splitCsv(line);
                if (p.length < 6) continue; // id,username,name,email,contact,department
                String id   = p[0].trim();
                String user = p[1].trim();
                String name = p[2].trim();
                String dept = normalizeDept(p[5]);

                byDept.computeIfAbsent(dept, k -> new ArrayList<>())
                      .add(new Doctor(id, user, name, dept));
            }
        } catch (IOException e) {
            e.printStackTrace();
            byDept = new LinkedHashMap<>();
        }
    }

    /** Returns doctors for a department (empty list if none). */
    public static synchronized List<Doctor> byDepartment(String dept) {
        ensureLoaded();
        return new ArrayList<>(byDept.getOrDefault(normalizeDept(dept), Collections.emptyList()));
    }

    /** Convenience: set a JComboBox<String> with "Name [ID]" items. */
public static void populateDoctorCombo(javax.swing.JComboBox<String> combo, String dept) {
    java.util.List<Doctor> docs = byDepartment(dept);
    javax.swing.DefaultComboBoxModel<String> m = new javax.swing.DefaultComboBoxModel<>();
    m.addElement("No preference");                 // add exactly once
    for (Doctor d : docs) m.addElement(d.name + " [" + d.id + "]");
    if (docs.isEmpty()) m.addElement("(No doctors available)");
    combo.setModel(m);                             // overwrite any old items
    combo.setSelectedIndex(docs.isEmpty() ? 0 : 1);
}


    /** Build a model for JComboBox<String> with "Name [ID]" items. */
    public static DefaultComboBoxModel<String> buildDoctorModel(String dept) {
        List<Doctor> docs = byDepartment(dept);
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        if (docs.isEmpty()) {
            m.addElement("(No doctors available)");
        } else {
            for (Doctor d : docs) m.addElement(displayOf(d));
        }
        return m;
    }

    /** If you need the selected Doctor back from the displayed string. */
public static Doctor findByDisplay(String display, String dept) {
    if (display == null) return null;
    String disp = display.trim();
    if (disp.equalsIgnoreCase("No preference") || disp.startsWith("(")) return null;

    // Try exact "Name [ID]" first
    for (Doctor d : byDepartment(dept)) {
        if (displayOf(d).equals(disp)) return d;
    }

    // Tolerate plain "Name" or "Name (Dept)" or extra decorations
    String cleaned = stripDecorations(disp); // -> "Dr. Alice Tan"
    for (Doctor d : byDepartment(dept)) {
        if (d.name.equalsIgnoreCase(cleaned)) return d;
    }

    // Fallback: search across all depts (in case dept combo changed)
    ensureLoaded();
    for (java.util.List<Doctor> list : byDept.values())
        for (Doctor d : list)
            if (d.name.equalsIgnoreCase(cleaned) || displayOf(d).equals(disp)) return d;

    return null;
}

    // ---------- internals ----------

    private static synchronized void ensureLoaded() {
        if (byDept == null) reload();
    }

private static String normalizeDept(String s) {
    if (s == null) return "";
    String t = s.trim();

    // Canonicalize to **General Medicine**
    if (t.equalsIgnoreCase("General")
        || t.equalsIgnoreCase("General Med")
        || t.equalsIgnoreCase("Gen Med")
        || t.equalsIgnoreCase("General Medicine")
        || t.equalsIgnoreCase("General Medicine Dept")
        || t.equalsIgnoreCase("General Medicine Department")) {
        return "General Medicine";
    }

    // UK spelling → US spelling
    if (t.equalsIgnoreCase("Orthopaedics") || t.equalsIgnoreCase("Orthopaedic")) {
        return "Orthopedics";
    }

    // keep other dept names as-is (Cardiology, Dermatology, Neurology, Pediatrics, Orthopedics)
    return t;
}


    private static String displayOf(Doctor d) {
        return d.name + " [" + d.id + "]";
    }

    /** Simple CSV split with quote handling. */
    private static String[] splitCsv(String line) {
        List<String> out = new ArrayList<>();
        boolean inQ = false; StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQ) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { sb.append('"'); i++; }
                    else inQ = false;
                } else sb.append(c);
            } else {
                if (c == '"') inQ = true;
                else if (c == ',') { out.add(sb.toString()); sb.setLength(0); }
                else sb.append(c);
            }
        }
        out.add(sb.toString());
        return out.toArray(new String[0]);
    }
private static String stripDecorations(String s) {
    String x = s;
    x = x.replaceAll("\\s*\\(.*?\\)\\s*", ""); // remove " (Dept)"
    x = x.replaceAll("\\s*\\[.*?\\]\\s*", ""); // remove " [ID]"
    return x.replaceAll("\\s+", " ").trim();
}
    private DoctorDirectory() {}
}
