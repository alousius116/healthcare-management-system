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


public class Patient {
    // ------- Core info -------
    private String id;
    private String name;
    private String contact;          // phone
    private String email;

    // ------- Clinical info -------
    private String gender;
    private String disease;
    private String medicalHistory;   // notes/history

    // ------- Assignment -------
    private String assignedDoctorId; // doctor ID assigned

    // ------- Demographic -------
    private String address;          // persisted to CSV

    /** No-arg constructor */
    public Patient() {}

    /** Full constructor (9 args: ... assignedDoctorId, medicalHistory, address) */
    public Patient(String id,
                   String name,
                   String contact,
                   String email,
                   String gender,
                   String disease,
                   String assignedDoctorId,
                   String medicalHistory,
                   String address) {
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

    /** Backward-compatible constructor (8 args, no address). */
    public Patient(String id,
                   String name,
                   String contact,
                   String email,
                   String gender,
                   String disease,
                   String assignedDoctorId,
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
    public String getAssignedDoctorId() { return assignedDoctorId; }   // canonical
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

    // -------- CSV (id,name,contact,email,gender,disease,assignedDoctorId,medicalHistory,address) --------
    public String toCsvLine() {
        return String.join(",",
            Csv.e(id),
            Csv.e(name),
            Csv.e(contact),
            Csv.e(email),
            Csv.e(gender),
            Csv.e(disease),
            Csv.e(assignedDoctorId),
            Csv.e(medicalHistory),
            Csv.e(address)
        );
    }

    public static Patient fromCsvLine(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = Csv.split(line, 9);
        if (p.length < 9) return null;
        return new Patient(
            Csv.u(p[0]), // id
            Csv.u(p[1]), // name
            Csv.u(p[2]), // contact
            Csv.u(p[3]), // email
            Csv.u(p[4]), // gender
            Csv.u(p[5]), // disease
            Csv.u(p[6]), // assignedDoctorId
            Csv.u(p[7]), // medicalHistory
            Csv.u(p[8])  // address
        );
    }

    // -------- Utils --------
    private static String nz(String s) { return (s == null) ? "" : s.trim(); }

    @Override
    public String toString() {
        return "Patient{" +
            "id='" + id + '\'' +
            ", name='" + name + '\'' +
            ", contact='" + contact + '\'' +
            ", email='" + email + '\'' +
            ", gender='" + gender + '\'' +
            ", disease='" + disease + '\'' +
            ", assignedDoctorId='" + assignedDoctorId + '\'' +
            ", address='" + address + '\'' +
            '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Patient)) return false;
        Patient other = (Patient) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    // ---- Lightweight CSV helper (quoted fields with commas/newlines) ----
    public static final class Csv {  // NOTE: static to avoid “non-static this” errors
        public static String e(String s) {
            if (s == null) return "";
            boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
            String t = s.replace("\"", "\"\"");
            return needQuotes ? ("\"" + t + "\"") : t;
        }
        public static String u(String s) { return s == null ? "" : s.trim(); }

        /** Split respecting quotes, and pad to expected columns. */
        public static String[] split(String line, int expected) {
            java.util.List<String> out = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            boolean inQuotes = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inQuotes) {
                    if (c == '"') {
                        if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                        else { inQuotes = false; }
                    } else {
                        cur.append(c);
                    }
                } else {
                    if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                    else if (c == '"') { inQuotes = true; }
                    else { cur.append(c); }
                }
            }
            out.add(cur.toString());
            while (out.size() < expected) out.add("");
            return out.toArray(new String[0]);
        }
    }
}

