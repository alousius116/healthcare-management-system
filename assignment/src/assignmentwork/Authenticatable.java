/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public interface Authenticatable {
    String getUsername();
    String getPassword(); // or getPasswordHash if you already hash

    /** Supports plaintext OR salted SHA-256 format: sha256$<base64-salt>$<hex-hash> */
    default boolean checkPassword(String raw) {
        String stored = getPassword();
        if (raw == null || stored == null) return false;

        stored = stored.trim();
        if (!stored.startsWith("sha256$")) {
            // legacy/plaintext
            return raw.equals(stored);
        }

        // salted SHA-256 verify
        try {
            String[] p = stored.split("\\$");
            // p[0] = "sha256"
            byte[] salt = java.util.Base64.getDecoder().decode(p[1]);
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            byte[] out = md.digest();
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString().equalsIgnoreCase(p[2]);
        } catch (Throwable t) {
            return false;
        }
    }
}
