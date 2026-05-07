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


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Patient {
    // ------- Core info -------
    private String id;
    private String name;
    private String contact;   // phone
    private String email;

    // ------- Clinical info -------
    private String gender;
    private String disease;
    private String medicalHistory;   // notes/history

    // ------- Assignment -------
    private String assignedDoctorId; // doctor ID assigned

    // ------- Demographic -------
    private String address;          // persisted to TXT

    public Patient() {}

    public Patient(String id, String name, String contact, String email,
                   String gender, String disease, String assignedDoctorId,
                   String medicalHistory, String address) {
        this.id = nz(id);
        this.name = nz(name);
        this.contact = nz(contact);
        this.email = nz(email);
        this.gender = nz(gender);
        this.disease = nz(disease);
        this.assignedDoctorId = nz(assignedDoctorId);
        this.medicalHistory = nz(medicalHistory);
        this.address = nz(address);
    }

    // Back-compat (no address)
    public Patient(String id, String name, String contact, String email,
                   String gender, String disease, String assignedDoctorId,
                   String medicalHistory) {
        this(id, name, contact, email, gender, disease, assignedDoctorId, medicalHistory, "");
    }

    // -------- Getters --------
    public String getId()               { return id; }
    public String getName()             { return name; }
    public String getContact()          { return contact; }
    public String getEmail()            { return email; }
    public String getGender()           { return gender; }
    public String getDisease()          { return disease; }
    public String getAssignedDoctorId() { return assignedDoctorId; }
    public String getMedicalHistory()   { return medicalHistory; }
    public String getAddress()          { return address; }

    /** Alias for older code that expects getDoctorId() */
    public String getDoctorId()         { return getAssignedDoctorId(); }

    // -------- Setters --------
    public void setId(String id)                             { this.id = nz(id); }
    public void setName(String name)                         { this.name = nz(name); }
    public void setContact(String contact)                   { this.contact = nz(contact); }
    public void setEmail(String email)                       { this.email = nz(email); }
    public void setGender(String gender)                     { this.gender = nz(gender); }
    public void setDisease(String disease)                   { this.disease = nz(disease); }
    public void setAssignedDoctorId(String assignedDoctorId) { this.assignedDoctorId = nz(assignedDoctorId); }
    public void setMedicalHistory(String medicalHistory)     { this.medicalHistory = nz(medicalHistory); }
    public void setAddress(String address)                   { this.address = nz(address); }
    /** Alias for older code that calls setDoctorId(...) */
    public void setDoctorId(String doctorId)                 { setAssignedDoctorId(doctorId); }

    // -------- TXT row helpers (id,name,contact,email,gender,disease,assignedDoctorId,medicalHistory,address) --------
    public String toTxtRow() {
        return String.join(",",
            esc(id), esc(name), esc(contact), esc(email),
            esc(gender), esc(disease), esc(assignedDoctorId),
            esc(medicalHistory), esc(address)
        );
    }

    public static Patient fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = split(line, 9);
        if (p == null) return null;
        return new Patient(
            u(p[0]), u(p[1]), u(p[2]), u(p[3]),
            u(p[4]), u(p[5]), u(p[6]), u(p[7]), u(p[8])
        );
    }

    // -------- Utils --------
    private static String nz(String s) { return (s == null) ? "" : s.trim(); }
    private static String u(String s)  { return (s == null) ? "" : s.trim(); }

    private static String esc(String s) {
        if (s == null) return "";
        boolean q = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String t = s.replace("\"", "\"\"");
        return q ? ("\"" + t + "\"") : t;
    }
    private static String[] split(String line, int expected) {
        List<String> out = new ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQ) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQ = false;
                } else cur.append(c);
            } else {
                if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                else if (c == '"') { inQ = true; }
                else cur.append(c);
            }
        }
        out.add(cur.toString());
        if (out.size() != expected) return null;
        return out.toArray(new String[0]);
    }

    @Override public String toString() { return "Patient{id='" + id + "', name='" + name + "'}"; }
    @Override public boolean equals(Object o) {
        if (!(o instanceof Patient)) return false;
        return Objects.equals(id, ((Patient) o).id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
}
