/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;



public final class AuthUtil {
    private AuthUtil() {}

    // --- CSV helpers / BOM ---
    public static String stripBom(String s) {
        if (s == null) return "";
        return (!s.isEmpty() && s.charAt(0) == '\uFEFF') ? s.substring(1) : s;
    }

    public static String normalizeCsvField(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    // --- Password verify/hash (matches your AdminChangePassword usage) ---
    public static boolean verifyPassword(String inputPlain, String stored) {
        if (stored == null) return false;
        stored = normalizeCsvField(stored);

        // hashed: sha256$<base64-salt>$<hex>
        if (stored.startsWith("sha256$")) {
            try {
                String[] p = stored.split("\\$");
                byte[] salt = java.util.Base64.getDecoder().decode(p[1]);
                String calc = sha256Hex(salt, inputPlain);
                return p[2].equalsIgnoreCase(calc);
            } catch (Throwable t) {
                return false;
            }
        }
        // plaintext
        return java.util.Objects.equals(inputPlain, stored);
    }

    public static String hashPassword(String plain) {
        byte[] salt = new byte[16];
        new java.security.SecureRandom().nextBytes(salt);
        String hex = sha256Hex(salt, plain);
        String b64 = java.util.Base64.getEncoder().encodeToString(salt);
        return "sha256$" + b64 + "$" + hex;
    }

    private static String sha256Hex(byte[] salt, String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            byte[] out = md.digest();
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
