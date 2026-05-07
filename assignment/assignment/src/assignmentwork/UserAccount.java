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
public class UserAccount {
     private String username;
    private String name;
    private String email;
    private String contactNumber;
    private String role;
    private String password;
    private boolean enabled = true; // default enabled

    // Constructor used in your RegisterUsers
    public UserAccount(String username, String name, String email,
                       String contactNumber, String role, String password) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.contactNumber = contactNumber;
        this.role = role;
        this.password = password;
        this.enabled = true;
    }

    // Full constructor used by CSV loader
    public UserAccount(String username, String name, String email,
                       String contactNumber, String role, String password, boolean enabled) {
        this(username, name, email, contactNumber, role, password);
        this.enabled = enabled;
    }

    // Getters / setters (used throughout your UI)
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContactNumber() { return contactNumber; }
    public String getRole() { return role; }
    public String getPassword() { return password; }
    public boolean isEnabled() { return enabled; }

    public void setUsername(String v) { this.username = v; }
    public void setName(String v) { this.name = v; }
    public void setEmail(String v) { this.email = v; }
    public void setContactNumber(String v) { this.contactNumber = v; }
    public void setRole(String v) { this.role = v; }
    public void setPassword(String v) { this.password = v; }
    public void setEnabled(boolean v) { this.enabled = v; }

    /* ---------- CSV helpers ---------- */
    // Header order: username,name,email,contact,role,password,enabled
    public String toCsvLine() {
        String[] cols = new String[] {
                username, name, email, contactNumber, role, password, Boolean.toString(enabled)
        };
        return csvJoin(cols);
    }

    public static UserAccount fromCsvLine(String line) {
        String[] cols = csvSplit(line, 7);
        // Safety for old files that may not have 'enabled' column yet
        boolean en = true;
        if (cols.length >= 7) {
            en = Boolean.parseBoolean(cols[6].trim());
        }
        return new UserAccount(
                safe(cols, 0), safe(cols, 1), safe(cols, 2),
                safe(cols, 3), safe(cols, 4), safe(cols, 5), en
        );
    }

    private static String safe(String[] a, int i) { return (i < a.length && a[i] != null) ? a[i] : ""; }

    private static String csvJoin(String[] row) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < row.length; i++) {
            String v = row[i] == null ? "" : row[i];
            boolean needQuotes = v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r");
            if (needQuotes) v = "\"" + v.replace("\"", "\"\"") + "\"";
            sb.append(v);
            if (i < row.length - 1) sb.append(",");
        }
        return sb.toString();
    }

    private static String[] csvSplit(String line, int expected) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"'); i++; // escaped quote
                    } else {
                        inQuotes = false;
                    }
                } else cur.append(ch);
            } else {
                if (ch == '"') inQuotes = true;
                else if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        // pad to expected length if needed
        while (out.size() < expected) out.add("");
        return out.toArray(new String[0]);
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserAccount)) return false;
        UserAccount that = (UserAccount) o;
        return Objects.equals(username, that.username);
    }

    @Override public int hashCode() { return Objects.hash(username); }
}

