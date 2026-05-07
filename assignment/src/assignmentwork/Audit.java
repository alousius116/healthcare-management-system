/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import assignmentwork.Session;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Audit {
    private Audit() {}

    private static final Path LOG = Paths.get("assignment", "logs", "audit.txt");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Append one line to assignment/logs/audit.txt with time, user, role, action. */
    public static void log(String action) {
        try {
            Files.createDirectories(LOG.getParent());
            String who  = (Session.username == null ? "-" : Session.username);
            String role = (Session.role == null ? "-" : Session.role);
            String line = String.join(",",
                    LocalDateTime.now().format(FMT),
                    esc(who),
                    esc(role),
                    esc(action)
            ) + System.lineSeparator();
            Files.write(LOG, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    private static String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}
