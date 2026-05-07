/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class Session {
// ========= Basic identity =========
    public static String username;      // e.g., "admin01", "doc1", "nurseA", "pat5"
    public static String displayName;   // e.g., "Alice Tan", "Dr. Bob"
    public static String role;          // "Admin" | "Doctor" | "Nurse" | "Patient"

    // ========= Role-specific IDs =========
    public static String currentDoctorId;   // e.g., "D001"
    public static String currentPatientId;  // e.g., "P015"
    public static String currentNurseId;    // e.g., "N003"

    // ========= Login / Logout =========

    /** Call this right after validating credentials (username/name/role). */
    public static void login(String roleName, String userName, String dispName) {
        username    = nz(userName);
        displayName = nz(dispName);
        role        = nz(roleName);
        clearRoleIds(); // caller should set the matching role ID next
    }

    /** Convenience: login with a UserAccount (your existing model). */
    public static void loginAs(UserAccount u) {
        if (u == null) { clear(); return; }
        username    = nz(u.getUsername());
        displayName = nz(u.getName());
        role        = nz(u.getRole());
        clearRoleIds();
    }

    /** Clears the whole session (use on logout). */
    public static void logout() { clear(); }

    /** Fully clears everything. */
    public static void clear() {
        username = null;
        displayName = null;
        role = null;
        clearRoleIds();
    }

    /** Clears only role-specific IDs. */
    public static void clearRoleIds() {
        currentDoctorId = null;
        currentPatientId = null;
        currentNurseId = null;
    }

    // ========= Context setters for role IDs =========

    public static void setDoctorContext(String doctorId) {
        currentDoctorId = idz(doctorId);
        currentPatientId = null;
        currentNurseId = null;
    }

    public static void setPatientContext(String patientId) {
        currentPatientId = idz(patientId);
        currentDoctorId = null;
        currentNurseId = null;
    }

    public static void setNurseContext(String nurseId) {
        currentNurseId = idz(nurseId);
        currentDoctorId = null;
        currentPatientId = null;
    }

    // ========= State & role checks =========

    public static boolean isLoggedIn() {
        return username != null && !username.isBlank();
    }

    public static boolean hasAdmin() {
        return isLoggedIn() && "Admin".equalsIgnoreCase(role);
    }

    public static boolean hasDoctor() {
        return isLoggedIn() && "Doctor".equalsIgnoreCase(role)
               && currentDoctorId != null && !currentDoctorId.isBlank();
    }

    public static boolean hasNurse() {
        return isLoggedIn() && "Nurse".equalsIgnoreCase(role)
               && currentNurseId != null && !currentNurseId.isBlank();
    }

    public static boolean hasPatient() {
        return isLoggedIn() && "Patient".equalsIgnoreCase(role)
               && currentPatientId != null && !currentPatientId.isBlank();
    }

    // ========= Compatibility getters (used by My* screens) =========

    /** Returns the "user id" relevant to the current role.
     *  For Patient: returns currentPatientId; otherwise returns "" to avoid confusion. */
    public static String getUserId() {
        return (hasPatient() ? nz(currentPatientId) : "");
    }

    /** Returns the display name (safe for null). */
    public static String getUserName() {
        return nz(displayName);
    }

    /** Role (safe). */
    public static String getRole() {
        return nz(role);
    }

    /** Specific getters if you need them elsewhere. */
    public static String getUsername()  { return nz(username); }
    public static String getDoctorId()  { return nz(currentDoctorId); }
    public static String getPatientId() { return nz(currentPatientId); }
    public static String getNurseId()   { return nz(currentNurseId); }

    // ========= Friendly labels =========

    /** A friendly line you can show on dashboards or headers. */
    public static String welcomeLine() {
        if (!isLoggedIn()) return "Welcome";
        String r = nz(role), name = nz(displayName);
        if (!r.isBlank() && !name.isBlank()) return "Welcome, " + r + " " + name;
        if (!name.isBlank()) return "Welcome, " + name;
        return "Welcome";
    }

    /** Short tag for logs: e.g., Admin:alice | Doctor(D001):Dr Bob */
    public static String auditTag() {
        String u = nz(username), n = nz(displayName), r = nz(role);
        String idTag = "";
        if ("Doctor".equalsIgnoreCase(r) && notBlank(currentDoctorId)) idTag = "(" + currentDoctorId + ")";
        else if ("Patient".equalsIgnoreCase(r) && notBlank(currentPatientId)) idTag = "(" + currentPatientId + ")";
        else if ("Nurse".equalsIgnoreCase(r) && notBlank(currentNurseId)) idTag = "(" + currentNurseId + ")";
        return r + idTag + ":" + n + "/" + u;
    }

    // ========= Ensure helpers (call at screen entry if needed) =========

    public static boolean ensureAdmin()  { return hasAdmin(); }
    public static boolean ensureDoctor() { return hasDoctor(); }
    public static boolean ensureNurse()  { return hasNurse(); }
    public static boolean ensurePatient(){ return hasPatient(); }

    // ========= Utils =========

    private static String nz(String s) { return (s == null) ? "" : s.trim(); }
    private static String idz(String s){ String x = nz(s); return x.isBlank() ? null : x; }
    private static boolean notBlank(String s){ return s != null && !s.isBlank(); }
}
