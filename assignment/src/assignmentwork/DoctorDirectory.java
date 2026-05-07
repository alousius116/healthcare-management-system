package assignmentwork;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Yumi
 */
import assignmentwork.TxtTable;
import javax.swing.DefaultComboBoxModel;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DoctorDirectory {
    private static final Path FILE = Paths.get("assignment/data/doctors.txt");
    private static final String HEADER = "id,username,name,email,contact,department";

    public static final class Doctor {
        public final String id, username, name, department;
        public Doctor(String id, String username, String name, String department) {
            this.id = id; this.username = username; this.name = name; this.department = department;
        }
        @Override public String toString() { return name; }
    }

    private static Map<String, List<Doctor>> byDept = null;

    /** Force reload from TXT (optional; auto-loads on first use). */
    public static synchronized void reload() {
        byDept = new LinkedHashMap<>();
        try {
            TxtTable.ensure(FILE, HEADER);
            for (String line : TxtTable.readBody(FILE)) {
                if (line == null || line.isBlank()) continue;
                String[] p = split(line);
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
        m.addElement("No preference");
        for (Doctor d : docs) m.addElement(d.name + " [" + d.id + "]");
        if (docs.isEmpty()) m.addElement("(No doctors available)");
        combo.setModel(m);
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

        for (Doctor d : byDepartment(dept)) if (displayOf(d).equals(disp)) return d;

        String cleaned = stripDecorations(disp); // -> "Dr. Alice Tan"
        for (Doctor d : byDepartment(dept)) if (d.name.equalsIgnoreCase(cleaned)) return d;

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

        if (t.equalsIgnoreCase("General")
            || t.equalsIgnoreCase("General Med")
            || t.equalsIgnoreCase("Gen Med")
            || t.equalsIgnoreCase("General Medicine")
            || t.equalsIgnoreCase("General Medicine Dept")
            || t.equalsIgnoreCase("General Medicine Department")) {
            return "General Medicine";
        }

        if (t.equalsIgnoreCase("Orthopaedics") || t.equalsIgnoreCase("Orthopaedic")) {
            return "Orthopedics";
        }
        return t;
    }

    private static String displayOf(Doctor d) { return d.name + " [ " + d.id + " ]"; }

    /** Quote-aware split. */
    private static String[] split(String line) {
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
        x = x.replaceAll("\\s*\\(.*?\\)\\s*", "");
        x = x.replaceAll("\\s*\\[.*?\\]\\s*", "");
        return x.replaceAll("\\s+", " ").trim();
    }

    private DoctorDirectory() {}
}
