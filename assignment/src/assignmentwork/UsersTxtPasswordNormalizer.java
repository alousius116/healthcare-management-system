/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.nio.file.*;
import java.util.*;

/**
 *
 * @author ASUS
 */
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Normalizes passwords in assignment/data/users.txt
 * - Leaves already-hashed rows (sha256$...) as-is
 * - Hashes plaintext passwords to format: sha256$<b64salt>$<hexhash>
 * - Writes a .bak backup and uses atomic replace
 */
public class UsersTxtPasswordNormalizer {

    public static void main(String[] args) {
        String path = (args.length > 0) ? args[0] : "assignment/data/users.txt";
        try {
            Result r = normalizeTxt(path);
            System.out.println("Done. Total rows: " + r.totalRows
                    + ", already hashed: " + r.alreadyHashed
                    + ", newly hashed: " + r.newlyHashed
                    + ", skipped (blank/malformed): " + r.skipped);
            System.out.println("Backup written to: " + Path.of(path).resolveSibling("users.txt.bak"));
        } catch (Exception e) {
            System.err.println("Normalize failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static class Result {
        public int totalRows, alreadyHashed, newlyHashed, skipped;
    }

    /** Normalize passwords in a TXT table (first row is header). */
    public static Result normalizeTxt(String usersTxtPath) throws Exception {
        Path txt = Path.of(usersTxtPath);
        if (!Files.exists(txt)) throw new IllegalStateException("Users file not found: " + txt);

        List<String> lines = Files.readAllLines(txt, StandardCharsets.UTF_8);
        if (lines.isEmpty()) throw new IllegalStateException("Users file is empty: " + txt);

        // detect header
        String header = lines.get(0);
        int userIdx = -1, roleIdx = -1, pwIdx = -1;
        String[] headerCols = splitLine(header);
        for (int i = 0; i < headerCols.length; i++) {
            String c = headerCols[i].trim().toLowerCase();
            if (c.equals("username")) userIdx = i;
            if (c.equals("role"))     roleIdx = i;
            if (c.equals("password")) pwIdx   = i;
        }
        if (userIdx < 0 || pwIdx < 0) {
            throw new IllegalStateException("Header must contain username and password columns.");
        }

        Result stats = new Result();
        List<String> out = new ArrayList<>(lines.size());
        out.add(header); // keep header

        for (int i = 1; i < lines.size(); i++) {
            String raw = lines.get(i);
            if (raw == null || raw.trim().isEmpty()) {
                out.add(raw); // preserve spacing
                continue;
            }
            stats.totalRows++;

            String[] parts = splitLine(raw);
            if (parts.length <= Math.max(userIdx, pwIdx)) {
                stats.skipped++; out.add(raw); continue;
            }

            String username = nz(parts[userIdx]);
            String role     = (roleIdx >= 0 && roleIdx < parts.length) ? nz(parts[roleIdx]) : "";
            String pw       = parts[pwIdx] == null ? "" : parts[pwIdx].trim();

            if (pw.isEmpty()) { stats.skipped++; out.add(raw); continue; }

            if (pw.startsWith("sha256$")) {
                stats.alreadyHashed++;
                out.add(raw);
            } else {
                parts[pwIdx] = hashPassword(pw);
                out.add(joinLine(parts));
                stats.newlyHashed++;
            }
        }

        // backup once
        Path bak = txt.resolveSibling("users.txt.bak");
        if (!Files.exists(bak)) Files.copy(txt, bak, StandardCopyOption.COPY_ATTRIBUTES);

        // atomic write
        Path tmp = txt.resolveSibling("users.txt.tmp");
        Files.write(tmp, out, StandardCharsets.UTF_8);
        Files.move(tmp, txt, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

        return stats;
    }

    // ---------- Login helper that reads TXT ----------
    public static boolean doctorLogin(String username, String inputPwd) {
        try {
            Path txt = Path.of("assignment/data", "users.txt");
            if (!Files.exists(txt)) return false;
            List<String> lines = Files.readAllLines(txt, StandardCharsets.UTF_8);
            if (lines.isEmpty()) return false;

            int pwIdx = -1, userIdx = -1, roleIdx = -1, enabledIdx = -1;
            String[] header = splitLine(lines.get(0));
            for (int i = 0; i < header.length; i++) {
                String c = header[i].trim().toLowerCase();
                if (c.equals("username")) userIdx = i;
                if (c.equals("password")) pwIdx   = i;
                if (c.equals("role"))     roleIdx = i;
                if (c.equals("enabled"))  enabledIdx = i;
            }
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = splitLine(lines.get(i));
                if (parts.length <= Math.max(Math.max(userIdx, pwIdx), roleIdx)) continue;
                if (!"doctor".equalsIgnoreCase(parts[roleIdx])) continue;
                if (!parts[userIdx].equalsIgnoreCase(username)) continue;
                if (enabledIdx >= 0 && !"true".equalsIgnoreCase(nz(parts[enabledIdx]))) return false;

                String stored = parts[pwIdx];
                return verifyPassword(inputPwd, stored);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // ---- hashing (salted SHA-256) ----
    private static String hashPassword(String plain) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String hex = sha256Hex(salt, plain);
        String b64 = Base64.getEncoder().encodeToString(salt);
        return "sha256$" + b64 + "$" + hex;
    }

    private static boolean verifyPassword(String inputPlain, String stored) {
        if (stored == null) return false;
        stored = stored.trim();
        if (stored.startsWith("sha256$")) {
            try {
                String[] p = stored.split("\\$");
                byte[] salt = Base64.getDecoder().decode(p[1]);
                String calc = sha256Hex(salt, inputPlain);
                return p[2].equalsIgnoreCase(calc);
            } catch (Throwable t) { return false; }
        } else {
            return Objects.equals(inputPlain, stored); // legacy plaintext
        }
    }

    private static String sha256Hex(byte[] salt, String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        md.update(s.getBytes(StandardCharsets.UTF_8));
        byte[] out = md.digest();
        StringBuilder sb = new StringBuilder(out.length * 2);
        for (byte b : out) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    // ---- TXT row helpers (quote-aware split/join) ----
    private static String[] splitLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '\"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    cur.append('\"'); i++; // escaped quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                out.add(cur.toString()); cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private static String joinLine(String[] parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String s = parts[i] == null ? "" : parts[i];
            if (s.contains(",") || s.contains("\"")) s = "\"" + s.replace("\"", "\"\"") + "\"";
            if (i > 0) sb.append(',');
            sb.append(s);
        }
        return sb.toString();
    }

    private static String nz(String s) { return (s == null) ? "" : s.trim(); }
}
