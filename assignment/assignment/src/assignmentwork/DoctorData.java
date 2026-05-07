/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.*;

/**
 *
 * @author ASUS
 */
public class DoctorData {
    private DoctorData() {}

    private static final Path CSV = Paths.get("data/doctors.txt");
    private static Map<String,String> usernameToId; // cache: username -> id

    public static synchronized String getIdByUsername(String username) {
        if (username == null) return null;
        ensureLoaded();
        return usernameToId.get(username.toLowerCase());
    }

    private static void ensureLoaded() {
        if (usernameToId != null) return;
        usernameToId = new HashMap<>();
        List<String> lines;
        try {
            if (!Files.exists(CSV)) return;
            lines = Files.readAllLines(CSV, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return;
        }
        for (String line : lines) {
            if (line == null || line.isBlank()) continue;
            String[] p = line.split(",", -1);
            if (p.length < 2) continue;
            String id = p[0].trim();
            String user = p[1].trim().toLowerCase();
            if (!id.isEmpty() && !user.isEmpty()) usernameToId.put(user, id);
        }
    }
}
