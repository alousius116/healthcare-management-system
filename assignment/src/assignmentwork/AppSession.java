/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class AppSession {
   private AppSession() {}

    // Common
    public static String role;
    public static String username;
    public static String displayName;

    // Doctor context
    public static String doctorId;
    public static String doctorName;

    // Patient context
    public static String patientId;
    public static String patientName;

    // Optional: quick reset on logout
    public static void clear() {
        role = username = displayName = null;
        doctorId = doctorName = null;
        patientId = patientName = null;
    }
}
