/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import assignmentwork.TxtTable;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * User repository backed by TXT (CSV-style rows).
 */
public class UserData {
    public static final List<UserAccount> users = new ArrayList<>();

    private static final Path FILE = Paths.get("assignment/data/users.txt");
    private static final String HEADER = "username,name,email,contact,role,password,enabled";

    /** Load users.txt into memory (replaces in-memory list). */
    public static synchronized void loadFromTxt() throws IOException {
        users.clear();
        TxtTable.ensure(FILE, HEADER);
        for (String line : TxtTable.readBody(FILE)) {
            if (line == null || line.trim().isEmpty()) continue;
            UserAccount ua = UserAccount.fromCsvLine(line);
            if (ua.getUsername() != null && !ua.getUsername().trim().isEmpty()
                && users.stream().noneMatch(u -> u.getUsername().equalsIgnoreCase(ua.getUsername()))) {
                users.add(ua);
            }
        }
    }

    /** Save all users to users.txt (atomic overwrite). */
    public static synchronized void saveToTxt() throws IOException {
        List<String> body = new ArrayList<>();
        for (UserAccount u : users) {
            body.add(u.toCsvLine());
        }
        TxtTable.overwrite(FILE, HEADER, body);
    }

    /* --------- Back-compat wrappers so old code keeps working --------- */
    /** Old name kept intentionally. Reads/writes TXT under the hood. */
    public static void loadFromCsv() throws IOException { loadFromTxt(); }
    public static void saveToCsv() throws IOException { saveToTxt(); }

    /* -------------------- Queries / helpers -------------------- */
    /** Find user by username (case-insensitive). */
    public static synchronized UserAccount findByUsername(String username) {
        if (username == null) return null;
        for (UserAccount u : users) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    /** Count users by role (case-insensitive). */
    public static synchronized int countByRole(String role) {
        if (role == null) return 0;
        int count = 0;
        for (UserAccount u : users) {
            if (u != null && u.getRole() != null && u.getRole().equalsIgnoreCase(role)) count++;
        }
        return count;
    }

    /** Return users by role (case-insensitive). */
    public static synchronized List<UserAccount> getByRole(String role) {
        List<UserAccount> list = new ArrayList<>();
        if (role == null) return list;
        for (UserAccount u : users) {
            if (u != null && u.getRole() != null && u.getRole().equalsIgnoreCase(role)) list.add(u);
        }
        return list;
    }

    public static synchronized List<UserAccount> getDoctors() { return getByRole("Doctor"); }
    public static synchronized List<UserAccount> getNurses()  { return getByRole("Nurse"); }
    public static synchronized List<UserAccount> getPatients(){ return getByRole("Patient"); }
    public static synchronized List<UserAccount> getAdmins()  { return getByRole("Admin"); }
}
