/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import javax.swing.JOptionPane;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;

/**
 *
 * @author Yumi
 */
public class AppointmentIO {
    public static boolean saveAppointment(
            String fullName, String contact, String email,
            String department, String doctorId, String date, String timeSlot,
            boolean guest, String patientId
    ) {
        String aptId = "APT" + (System.currentTimeMillis() % 1_000_000);

        Path csv = Paths.get("data/appointments.txt");
        try {
            Files.createDirectories(csv.getParent());
            if (!Files.exists(csv)) {
                Files.write(csv,
                    ("appointment_id,full_name,contact,email,department,doctor_id,date,time_slot,symptoms,status,guest,patient_id\n")
                    .getBytes(StandardCharsets.UTF_8));
            }
            String line = String.join(",",
                    csvEscape(aptId),
                    csvEscape(fullName),
                    csvEscape(contact),
                    csvEscape(email),
                    csvEscape(department),
                    csvEscape(doctorId),
                    date,
                    csvEscape(timeSlot),
                    "",                 // symptoms
                    "PENDING",
                    String.valueOf(guest),
                    csvEscape(patientId)
            );
            Files.write(csv, (line + "\n").getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Failed to save appointment: " + ex.getMessage());
            return false;
        }
    }

    private static String csvEscape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }

    private AppointmentIO() {}
}
