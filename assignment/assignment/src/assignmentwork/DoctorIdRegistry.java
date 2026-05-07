/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 *
 * @author ASUS
 */
public class DoctorIdRegistry {
       private static final Path CSV = Paths.get("data/doctor_ids.txt");

    private static Map<String,String> cache = null;
 
    private static synchronized void load() throws IOException {

        if (cache != null) return;

        cache = new LinkedHashMap<>();

        if (!Files.exists(CSV)) return;

        try (BufferedReader br = Files.newBufferedReader(CSV, StandardCharsets.UTF_8)) {

            String line;

            while ((line = br.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split(",", 2);

                if (p.length == 2) cache.put(p[0].trim(), p[1].trim());

            }

        }

    }
 
    public static synchronized String getIdByUsername(String u) {

        try { load(); } catch (IOException e) { e.printStackTrace(); }

        return cache.get(u);

    }
 
    public static synchronized String getOrCreateIdByUsername(String u) {

        try { load(); } catch (IOException e) { e.printStackTrace(); }

        String id = cache.get(u);

        if (id != null && !id.isBlank()) return id;
 
        int max = 0;

        for (String v : cache.values()) {

            if (v.matches("D\\d+")) {

                int n = Integer.parseInt(v.substring(1));

                if (n > max) max = n;

            }

        }

        String newId = String.format("D%03d", max + 1);

        try { Files.createDirectories(CSV.getParent()); } catch (IOException ignore) {}

        try (BufferedWriter bw = Files.newBufferedWriter(CSV, StandardCharsets.UTF_8,

                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {

            bw.write(u + "," + newId);

            bw.newLine();

        } catch (IOException e) { e.printStackTrace(); }

        cache.put(u, newId);

        return newId;

    }
 
    public static synchronized void clearCache() { cache = null; }
 
}
