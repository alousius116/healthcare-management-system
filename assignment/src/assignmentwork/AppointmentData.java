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
import assignmentwork.Patient;
import assignmentwork.PatientData;

public class AppointmentData {
    public static final List<Appointment> allAppointments = new ArrayList<>();

    /** TXT file path. */
    private static final Path FILE = Paths.get("assignment/data/appointments.txt");

    /** Header written to the first line of the TXT file. */
    private static final String HEADER = Appointment.TXT_HEADER;

    // Keep the latest numeric part we've ever issued/seen (monotonic)
    private static long lastId = 0L;

    static {
        loadFromTxt();
        seedDemoDataIfEmpty();
    }

    // ---------- Basic accessors ----------
    public static List<Appointment> getAllAppointments() { return allAppointments; }

    public static void add(Appointment a) { if (a != null) allAppointments.add(a); }

    /** Add and immediately persist to TXT. */
    public static synchronized void addAppointment(Appointment a) throws IOException {
        if (a == null) return;
        allAppointments.add(a);
        saveToTxt();
    }

    public static Appointment findById(String appointmentId) {
        if (appointmentId == null) return null;
        for (Appointment a : allAppointments) {
            if (a != null && appointmentId.equalsIgnoreCase(a.getAppointmentId())) return a;
        }
        return null;
    }

    /** Replace (or add) and persist. */
    public static synchronized void update(Appointment updated) throws IOException {
        if (updated == null) return;
        for (int i = 0; i < allAppointments.size(); i++) {
            Appointment a = allAppointments.get(i);
            if (a != null && updated.getAppointmentId().equalsIgnoreCase(a.getAppointmentId())) {
                allAppointments.set(i, updated);
                saveToTxt();
                return;
            }
        }
        allAppointments.add(updated);
        saveToTxt();
    }

    /** Set status, persist after change. */
    public static synchronized boolean setStatus(String appointmentId, String newStatus, String doctorIdOrNull) {
        Appointment a = findById(appointmentId);
        if (a == null) return false;
        if (doctorIdOrNull != null && !doctorIdOrNull.isBlank()
                && !doctorIdOrNull.equalsIgnoreCase(a.getDoctorId())) {
            return false; // not the assigned doctor
        }
        a.setStatus(newStatus == null ? "" : newStatus.trim());
        try { saveToTxt(); return true; }
        catch (IOException e) { e.printStackTrace(); return false; }
    }

    // ---------- ID generation ----------
    public static synchronized String nextId() {
        long now = System.currentTimeMillis();
        if (now <= lastId) now = lastId + 1;
        lastId = now;
        return "APT" + now; // e.g. APT1736359870123
    }

    // ---------- TXT I/O ----------
    public static void loadFromTxt() {
        allAppointments.clear();
        long seenMax = 0L;
        try {
            ensureFileWithHeader();
            try (BufferedReader br = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (first) { first = false; if (line.trim().equalsIgnoreCase(HEADER)) continue; }
                    if (line.trim().isEmpty()) continue;

                    Appointment a = Appointment.fromTxtRow(line);
                    if (a != null) {
                        allAppointments.add(a);
                        // track max ID
                        String id = a.getAppointmentId();
                        if (id != null) {
                            String digits = id.replaceAll("\\D", "");
                            if (!digits.isEmpty()) {
                                try {
                                    long v = Long.parseLong(digits);
                                    if (v > seenMax) seenMax = v;
                                } catch (NumberFormatException ignore) {}
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (seenMax > lastId) lastId = seenMax;
    }

    public static void saveToTxt() throws IOException {
        ensureParentDir();
        try (BufferedWriter bw = Files.newBufferedWriter(
                 FILE, StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
             PrintWriter pw = new PrintWriter(bw)) {
            pw.println(HEADER);
            for (Appointment a : allAppointments) if (a != null) pw.println(a.toTxtRow());
        }
    }

    // ---------- Confirm flow ----------
    public static synchronized Patient confirmAndLinkPatient(String appointmentId) {
        Appointment a = findById(appointmentId);
        if (a == null) return null;

        Patient p = ensurePatientFor(a);  // create or fetch a patient
        a.setStatus("Confirmed");
        try { saveToTxt(); } catch (IOException ignored) {}
        return p;
    }

    /** Create (or find) a patient for the appointment. */
    private static Patient ensurePatientFor(Appointment a) {
        if (a.getPatientId() != null && !a.getPatientId().isBlank()) {
            Patient linked = PatientData.findById(a.getPatientId());
            if (linked != null) return linked;
        }

        Patient p = findByEmailOrContactScan(a.getEmail(), a.getContact());
        if (p == null) {
            String newId   = nextPatientId();
            String gender  = "Unknown";
            String disease = (a.getSymptoms() == null || a.getSymptoms().isBlank()) ? "-" : a.getSymptoms().trim();

            p = new Patient(
                newId,
                nz(a.getFullName()),
                nz(a.getContact()),
                nz(a.getEmail()),
                gender,
                disease,
                nz(a.getDoctorId()),
                ""
            );
            PatientData.addPatient(p);
        }

        a.setPatientId(p.getId());
        return p;
    }

    private static Patient findByEmailOrContactScan(String email, String contact) {
        String e = nz(email), c = nz(contact);
        for (Patient x : PatientData.getAllPatients()) {
            if (x == null) continue;
            if (!e.isEmpty() && e.equalsIgnoreCase(nz(x.getEmail())))   return x;
            if (!c.isEmpty() && c.equalsIgnoreCase(nz(x.getContact()))) return x;
        }
        return null;
    }

    private static String nextPatientId() {
        try { return PatientData.nextId(); }
        catch (Throwable t) {
            int max = 0;
            for (Patient p : PatientData.getAllPatients()) {
                if (p == null) continue;
                String id = p.getId();
                if (id != null && id.matches("P\\d+")) {
                    max = Math.max(max, Integer.parseInt(id.substring(1)));
                }
            }
            return String.format("P%03d", max + 1);
        }
    }

    // ---------- Helpers ----------
    private static void ensureFileWithHeader() throws IOException {
        ensureParentDir();
        if (!Files.exists(FILE)) {
            try (BufferedWriter bw = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 PrintWriter pw = new PrintWriter(bw)) {
                pw.println(HEADER);
            }
        }
    }
    private static void ensureParentDir() throws IOException {
        Path dir = FILE.toAbsolutePath().getParent();
        if (dir != null && !Files.exists(dir)) Files.createDirectories(dir);
    }
    private static String nz(String s){ return (s == null) ? "" : s.trim(); }

    // ---------- Demo data ----------
    public static void seedDemoDataIfEmpty() {
        if (!allAppointments.isEmpty()) return;

        allAppointments.add(new Appointment(nextId(),"John","0123456789","john@gmail.com",
                "Gastroenterology","D061","2025-09-05","09:00","Stomach pain","Pending",false));

        allAppointments.add(new Appointment(nextId(),"Ali","0112222333","ali@gmail.com",
                "Cardiology","D001","2025-09-06","10:00","Chest discomfort","Pending",false));

        allAppointments.add(new Appointment(nextId(),"Adam","0198888777","adam@gmail.com",
                "Cardiology","D002","2025-09-07","11:00","Palpitations","Confirmed",false));
        try { allAppointments.get(allAppointments.size()-1).setPatientId("P003"); } catch (Throwable ignore) {}

        allAppointments.add(new Appointment(nextId(),"Eve","0170000000","eve@gmail.com",
                "Dermatology","D022","2025-09-08","14:00","Rash","Pending",false));

        try { saveToTxt(); } catch (IOException ignored) {}
    }
}
