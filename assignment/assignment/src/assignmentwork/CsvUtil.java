/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 *
 * @author ASUS
 */
public class CsvUtil {
     private CsvUtil() {}

    /** Ensure parent folder exists and file exists with header line. */
    public static void ensureFileWithHeader(String csvPath, String header) {
        try {
            Path p = Paths.get(csvPath);
            Path parent = p.getParent();
            if (parent != null) Files.createDirectories(parent);
            if (!Files.exists(p)) {
                try (BufferedWriter bw = Files.newBufferedWriter(p, StandardCharsets.UTF_8)) {
                    bw.write(header);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
