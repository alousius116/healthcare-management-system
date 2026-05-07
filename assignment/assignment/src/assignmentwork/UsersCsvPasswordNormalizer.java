/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

/**
 *
 * @author ASUS
 */
public class UsersCsvPasswordNormalizer {
      public static void main(String[] args) {
        String path = (args.length > 0) ? args[0] : "data/users.txt";
        try {
            Result r = normalize(path);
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

    public static Result normalize(String usersCsvPath) throws Exception {
        Path csv = Path.of(usersCsvPath);
        if (!Files.exists(csv)) throw new IllegalStateException("Users file not found: " + csv);

        List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        if (lines.isEmpty()) throw new IllegalStateException("Users file is empty: " + csv);

        // detect header
        String header = lines.get(0);
        int userIdx = -1, roleIdx = -1, pwIdx = -1;
        String[] headerCols = splitCsvLine(header);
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
        out.add(header); // keep header as-is

        for (int i = 1; i < lines.size(); i++) {
            String raw = lines.get(i);
            if (raw == null || raw.trim().isEmpty()) {
                out.add(raw); // preserve blank line spacing
                continue;
            }
            stats.totalRows++;

            String[] parts = splitCsvLine(raw);
            if (parts.length <= Math.max(userIdx, pwIdx)) {
                stats.skipped++; out.add(raw); continue;
            }

            String username = nz(parts[userIdx]);
            String role     = (roleIdx >= 0 && roleIdx < parts.length) ? nz(parts[roleIdx]) : "";
            String pw       = parts[pwIdx] == null ? "" : parts[pwIdx].trim();

            if (pw.isEmpty()) {
                // Nothing to hash; keep row unchanged
                stats.skipped++; out.add(raw); continue;
            }

            if (pw.startsWith("sha256$")) {
                stats.alreadyHashed++;
                out.add(raw);
            } else {
                // hash plaintext -> salted SHA-256 (sha256$<b64salt>$<hex>)
                parts[pwIdx] = hashPassword(pw);
                out.add(joinCsv(parts));
                stats.newlyHashed++;
            }
        }

        // backup once
        Path bak = csv.resolveSibling("users.txt.bak");
        if (!Files.exists(bak)) Files.copy(csv, bak, StandardCopyOption.COPY_ATTRIBUTES);

        // atomic write
        Path tmp = csv.resolveSibling("users.txt.tmp");
        Files.write(tmp, out, StandardCharsets.UTF_8);
        Files.move(tmp, csv, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

        return stats;
    }

    // ---------- Login helper (uses the SAME verifyPassword) ----------

    public static boolean doctorLogin(String username, String inputPwd) throws IOException {
        Path csv = Path.of("data", "users.txt");
        List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        if (lines.isEmpty()) return false;

        int pwIdx = -1, userIdx = -1, roleIdx = -1, enabledIdx = -1;
        String[] header = splitCsvLine(lines.get(0));
        for (int i = 0; i < header.length; i++) {
            String c = header[i].trim().toLowerCase();
            if (c.equals("username")) userIdx = i;
            if (c.equals("password")) pwIdx   = i;
            if (c.equals("role"))     roleIdx = i;
            if (c.equals("enabled"))  enabledIdx = i;
        }
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = splitCsvLine(lines.get(i));
            if (parts.length <= Math.max(Math.max(userIdx, pwIdx), roleIdx)) continue;
            if (!"doctor".equalsIgnoreCase(parts[roleIdx])) continue;
            if (!parts[userIdx].equalsIgnoreCase(username)) continue;
            if (enabledIdx >= 0 && !"true".equalsIgnoreCase(parts[enabledIdx].trim())) return false;

            String stored = parts[pwIdx];
            return verifyPassword(inputPwd, stored); // <-- now exists in this class
        }
        return false;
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
                // p[0] = "sha256", p[1] = base64salt, p[2] = hexhash
                byte[] salt = Base64.getDecoder().decode(p[1]);
                String calc = sha256Hex(salt, inputPlain);
                return p[2].equalsIgnoreCase(calc);
            } catch (Throwable t) {
                return false; // corrupted stored format
            }
        } else {
            // legacy plaintext match
            return Objects.equals(inputPlain, stored);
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

    // ---- CSV helpers (quote-aware split/join) ----

    private static String[] splitCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '\"') {
                // toggle quotes OR double quote escape
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    cur.append('\"'); i++; // skip escaped quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private static String joinCsv(String[] parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String s = parts[i] == null ? "" : parts[i];
            if (s.contains(",") || s.contains("\"")) {
                s = "\"" + s.replace("\"", "\"\"") + "\"";
            }
            if (i > 0) sb.append(',');
            sb.append(s);
        }
        return sb.toString();
    }

    private static String nz(String s) { return (s == null) ? "" : s.trim(); }
}
