/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.nio.file.*;

/**
 *
 * @author Yumi
 */
import java.nio.charset.StandardCharsets;
import javax.swing.JOptionPane;

public class AppointmentIO {
    private static final Path FILE   = Paths.get("assignment/data/appointments.txt");
    private static final String HEADER =
        "appointment_id,full_name,contact,email,department,doctor_id,date,time_slot,symptoms,status,guest,patient_id";

    private AppointmentIO() {}

    public static boolean saveAppointment(
            String fullName, String contact, String email,
            String department, String doctorId, String date, String timeSlot,
            boolean guest, String patientId
    ) {
        String aptId = "APT" + (System.currentTimeMillis() % 1_000_000);

        try {
            ensureHeader();

            String line = String.join(",",
                esc(aptId),
                esc(fullName),
                esc(contact),
                esc(email),
                esc(department),
                esc(doctorId),
                esc(date),
                esc(timeSlot),
                esc(""),           // symptoms
                esc("PENDING"),
                String.valueOf(guest),
                esc(patientId)
            ) + System.lineSeparator();

            Files.write(FILE, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.APPEND, StandardOpenOption.CREATE);
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Failed to save appointment: " + ex.getMessage());
            return false;
        }
    }

    /** Ensure folder exists and file exists with header. */
    private static void ensureHeader() throws Exception {
        Path parent = FILE.getParent();
        if (parent != null) Files.createDirectories(parent);
        if (!Files.exists(FILE)) {
            Files.write(FILE, (HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        }
    }

    /** Quote-aware CSV-style escaping for .txt rows. */
    private static String esc(String s) {
        if (s == null) return "";
        boolean needsQ = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        if (!needsQ) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
