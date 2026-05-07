/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import assignmentwork.Patient;
import assignmentwork.PatientData;

/**
 *
 * @author ASUS
 */
public class AppointmentData {
 public static final List<Appointment> allAppointments = new ArrayList<>();

    /** TXT file path (CSV-in-.txt format). */
    private static final Path FILE = Paths.get("assignment/data/appointments.txt");

    /** Header written to the first line of the TXT file. */
    private static final String HEADER =
        "appointment_id,full_name,contact,email,department,doctor_id,date,time_slot,symptoms,status,guest,patient_id";

    // Keep the latest numeric part we've ever issued/seen (monotonic)
    private static long lastId = 0L;

    static {
        loadFromCsv();          // reads from FILE (txt)
        seedDemoDataIfEmpty();  // seeds and saves if empty
    }

    // ---------- Basic accessors ----------
    /** Back-compat alias some code expects. */
    public static List<Appointment> getAll() { return getAllAppointments(); }
    public static List<Appointment> getAllAppointments() { return allAppointments; }

    /** Back-compat: adds to memory only (no auto-save). */
    public static void add(Appointment a) { if (a != null) allAppointments.add(a); }

    /** Preferred: add and immediately persist to TXT. */
    public static synchronized void addAppointment(Appointment a) throws IOException {
        if (a == null) return;
        allAppointments.add(a);
        saveToCsv();
    }

    public static Appointment findById(String appointmentId) {
        if (appointmentId == null) return null;
        for (Appointment a : allAppointments) {
            if (a != null && appointmentId.equalsIgnoreCase(a.getAppointmentId())) return a;
        }
        return null;
    }

    /** Replace (or add) an appointment and persist. */
    public static synchronized void update(Appointment updated) throws IOException {
        if (updated == null) return;
        for (int i = 0; i < allAppointments.size(); i++) {
            Appointment a = allAppointments.get(i);
            if (a != null && updated.getAppointmentId().equalsIgnoreCase(a.getAppointmentId())) {
                allAppointments.set(i, updated);
                saveToCsv();
                return;
            }
        }
        allAppointments.add(updated);
        saveToCsv();
    }

    /** Convenience: set status (optionally ensure the caller doctor matches). */
    public static synchronized boolean setStatus(String appointmentId, String newStatus, String doctorIdOrNull) {
        Appointment a = findById(appointmentId);
        if (a == null) return false;
        if (doctorIdOrNull != null && !doctorIdOrNull.isBlank() &&
            !doctorIdOrNull.equalsIgnoreCase(a.getDoctorId())) {
            return false; // not owner
        }
        a.setStatus(newStatus == null ? "" : newStatus.trim());
        try { saveToCsv(); return true; }
        catch (IOException e) { e.printStackTrace(); return false; }
    }

    // ---------- ID generation (fixed: uses long, no int overflow) ----------
    /** Generates a monotonic appointment id that never overflows int. */
    public static synchronized String nextId() {
        long now = System.currentTimeMillis();   // 13 digits, safe in long
        if (now <= lastId) now = lastId + 1;     // keep strictly increasing
        lastId = now;
        return "APT" + now;                      // e.g. APT1736359870123
    }

    // ---------- CSV I/O over TXT file ----------
    /** Reads appointments from FILE (CSV-in-.txt). */
    public static void loadFromCsv() {
        allAppointments.clear();
        long seenMax = 0L;
        try {
            ensureFileWithHeader();
            try (BufferedReader br = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (first) {
                        first = false;
                        if (line.trim().equalsIgnoreCase(HEADER)) continue; // skip header
                    }
                    if (line.trim().isEmpty()) continue;

                    // Use your existing Appointment CSV parser
                    Appointment a = Appointment.fromCsvLine(line);
                    if (a != null) {
                        allAppointments.add(a);

                        // update seenMax from any existing APT<digits> id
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
        // keep lastId at least as high as what we saw on disk
        if (seenMax > lastId) lastId = seenMax;
    }

    /** Writes appointments to FILE (CSV-in-.txt). */
    public static void saveToCsv() throws IOException {
        ensureParentDir();
        try (BufferedWriter bw = Files.newBufferedWriter(
                 FILE,
                 StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE,
                 StandardOpenOption.TRUNCATE_EXISTING,
                 StandardOpenOption.WRITE);
             PrintWriter pw = new PrintWriter(bw)) {

            pw.println(HEADER);
            for (Appointment a : allAppointments) {
                if (a != null) pw.println(a.toCsvLine());
            }
        }
    }

    // ---------- Confirm flow ----------
    /** Call this from your Confirm button. Links/creates the patient and persists. */
    public static synchronized Patient confirmAndLinkPatient(String appointmentId) {
        Appointment a = findById(appointmentId);
        if (a == null) return null;

        Patient p = ensurePatientFor(a);  // create or fetch a patient
        a.setStatus("Confirmed");
        try { saveToCsv(); } catch (IOException ignored) {}
        return p;
    }

    /** Create (or find) a patient for the appointment; set patientId on the appointment. */
    private static Patient ensurePatientFor(Appointment a) {
        // already linked?
        if (notBlank(a.getPatientId())) {
            Patient linked = PatientData.findById(a.getPatientId());
            if (linked != null) return linked;
        }

        // try match by email/contact
        Patient p = findByEmailOrContactScan(a.getEmail(), a.getContact());
        if (p == null) {
            // create minimal patient so Gender/Disease aren't blank in tables
            String newId   = nextPatientId();
            String gender  = "Unknown";
            String disease = notBlank(a.getSymptoms()) ? a.getSymptoms().trim() : "-";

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
            // fallback: compute from existing IDs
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
    private static boolean notBlank(String s){ return s != null && !s.trim().isEmpty(); }

    private static void ensureFileWithHeader() throws IOException {
        ensureParentDir();
        if (!Files.exists(FILE)) {
            try (BufferedWriter bw = Files.newBufferedWriter(
                     FILE, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 PrintWriter pw = new PrintWriter(bw)) {
                pw.println(HEADER);
            }
        }
    }

    private static void ensureParentDir() throws IOException {
        Path dir = FILE.toAbsolutePath().getParent();
        if (dir != null && !Files.exists(dir)) {
            Files.createDirectories(dir);
        }
    }

    private static String nz(String s){ return (s == null) ? "" : s.trim(); }

    // ---------- Demo data ----------
    /** Seed a few rows the first time so your screens show something. */
    public static void seedDemoDataIfEmpty() {
        if (!allAppointments.isEmpty()) return;

        // Use nextId() so we never collide with existing IDs
        allAppointments.add(new Appointment(nextId(),"jooo","012412412","jooo@gmail.com",
                "Gastroenterology","D061","2025-09-05","09:00","Stomach pain","Pending",false));

        allAppointments.add(new Appointment(nextId(),"Ali","0112222333","ali@gmail.com",
                "Cardiology","D001","2025-09-06","10:00","Chest discomfort","Pending",false));

        allAppointments.add(new Appointment(nextId(),"Alp","0198888777","alp@gmail.com",
                "Cardiology","D002","2025-09-07","11:00","Palpitations","Confirmed",false));
        // sample linkage
        try {
            Appointment last = allAppointments.get(allAppointments.size()-1);
            last.setPatientId("P003");
        } catch (Throwable ignore) {}

        allAppointments.add(new Appointment(nextId(),"Ewr","0170000000","ewr@gmail.com",
                "Dermatology","D022","2025-09-08","14:00","Rash","Pending",false));

        try { saveToCsv(); } catch (IOException ignored) {}
    }

    /** Sync patients with appointments: ensure each appointment has a Patient. */
    public static synchronized void backfillPatientsFromAppointments() {
        try { loadFromCsv(); } catch (Throwable ignore) {}

        boolean anyApChanged = false;
        for (Appointment ap : allAppointments) {
            if (ap == null) continue;

            // Try to find the patient by existing id
            Patient p = null;
            String pid = ap.getPatientId();
            if (pid != null && !pid.isBlank()) {
                p = PatientData.findById(pid);
            }

            // If still null, try match by email/contact
            if (p == null) {
                p = findByEmailOrContactScan(ap.getEmail(), ap.getContact());
            }

            // Create a minimal patient if we still can't find one
            if (p == null) {
                String newId   = nextPatientId();
                String gender  = "Unknown";
                String disease = (ap.getSymptoms() == null || ap.getSymptoms().isBlank())
                        ? "-" : ap.getSymptoms().trim();

                p = new Patient(
                        newId,
                        nz(ap.getFullName()),
                        nz(ap.getContact()),
                        nz(ap.getEmail()),
                        gender,
                        disease,
                        nz(ap.getDoctorId()),
                        ""
                );
                PatientData.addPatient(p);
                try { PatientData.saveAll(); } catch (Throwable ignore) {}
            } else {
                // Update missing doctor/disease from appointment
                boolean changed = false;
                if ((p.getAssignedDoctorId() == null || p.getAssignedDoctorId().isBlank())
                        && ap.getDoctorId() != null && !ap.getDoctorId().isBlank()) {
                    p.setAssignedDoctorId(ap.getDoctorId());
                    changed = true;
                }
                if ((p.getDisease() == null || p.getDisease().isBlank())
                        && ap.getSymptoms() != null && !ap.getSymptoms().isBlank()) {
                    p.setDisease(ap.getSymptoms());
                    changed = true;
                }
                if (changed) {
                    PatientData.updatePatient(p);
                    try { PatientData.saveAll(); } catch (Throwable ignore) {}
                }
            }

            // Link appointment to the patient we resolved/created
            if (pid == null || pid.isBlank() || !pid.equals(p.getId())) {
                ap.setPatientId(p.getId());
                anyApChanged = true;
            }
        }

        if (anyApChanged) {
            try { saveToCsv(); } catch (Throwable ignore) {}
        }
    }

    private AppointmentData() { /* no instances */ }
}
