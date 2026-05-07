/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author ASUS
 */
public class UserData {
    public static final List<UserAccount> users = new ArrayList<>();

    private static final String CSV_PATH = "data/users.txt";
    private static final String HEADER = "username,name,email,contact,role,password,enabled";

    /** Load users.txt into UserData.users (replaces in-memory list). */
    public static synchronized void loadFromCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        users.clear();
        File f = new File(CSV_PATH);
        if (!f.exists()) {
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                pw.println(HEADER);
            }
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }    // skip header
                if (line.trim().isEmpty()) continue;
                UserAccount ua = UserAccount.fromCsvLine(line);
                if (ua.getUsername() != null && !ua.getUsername().trim().isEmpty()
                        && users.stream().noneMatch(u -> u.getUsername().equalsIgnoreCase(ua.getUsername()))) {
                    users.add(ua);
                }
            }
        }
    }

    /** Save UserData.users to users.txt (overwrites file). */
    public static synchronized void saveToCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        File f = new File(CSV_PATH);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f, false), StandardCharsets.UTF_8))) {
            pw.println(HEADER);
            for (UserAccount u : users) {
                pw.println(u.toCsvLine());
            }
        }
    }

    /** Find user by username (case-insensitive). 
     * @param username the username to search
     * @return matching UserAccount or null
     */
    public static synchronized UserAccount findByUsername(String username) {
        if (username == null) return null;
        for (UserAccount u : users) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    /** Count how many users match a role (case-insensitive).
     * @param role role name (e.g., "Doctor")
     * @return number of users with that role
     */
    public static synchronized int countByRole(String role) {
        if (role == null) return 0;
        int count = 0;
        for (UserAccount u : users) {
            if (u != null && u.getRole() != null && u.getRole().equalsIgnoreCase(role)) {
                count++;
            }
        }
        return count;
    }

    /** Return users by role (case-insensitive).
     * @param role role name to filter
     * @return list of users with that role (never null)
     */
    public static synchronized List<UserAccount> getByRole(String role) {
        List<UserAccount> list = new ArrayList<>();
        if (role == null) return list;
        for (UserAccount u : users) {
            if (u != null && u.getRole() != null && u.getRole().equalsIgnoreCase(role)) {
                list.add(u);
            }
        }
        return list;
    }

    /** Convenience: Doctors.
     * @return list of doctors
     */
    public static synchronized List<UserAccount> getDoctors() {
        return getByRole("Doctor");
    }

    /** Convenience: Nurses.
     * @return list of nurses
     */
    public static synchronized List<UserAccount> getNurses() {
        return getByRole("Nurse");
    }

    /** Convenience: Patients.
     * @return list of patients
     */
    public static synchronized List<UserAccount> getPatients() {
        return getByRole("Patient");
    }

    /** Convenience: Admins.
     * @return list of admins
     */
    public static synchronized List<UserAccount> getAdmins() {
        return getByRole("Admin");
    }

}
