/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public final class TxtTable {
    private TxtTable() {}

    /** Ensure file exists with header (create dirs if needed). */
    public static void ensure(Path file, String header) throws IOException {
        if (!Files.exists(file)) {
            if (file.getParent() != null && Files.notExists(file.getParent())) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, List.of(header), StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            return;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            Files.write(file, List.of(header), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
            return;
        }
        String first = lines.get(0);
        if (!first.toLowerCase().startsWith(header.split(",")[0].toLowerCase())) {
            lines.add(0, header);
            Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        }
    }

    /** Read all lines excluding the header. */
    public static List<String> readBody(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty()) return List.of();
        return lines.subList(1, lines.size());
    }

    /** Append one CSV row (creates file+header if needed). */
    public static void append(Path file, String header, String line) throws IOException {
        ensure(file, header);
        Files.writeString(file, line + System.lineSeparator(),
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    /** Overwrite file completely with header + body lines (atomic replace). */
    public static void overwrite(Path file, String header, List<String> body) throws IOException {
        if (file.getParent() != null && Files.notExists(file.getParent())) {
            Files.createDirectories(file.getParent());
        }
        Path tmp = file.resolveSibling(file.getFileName().toString() + ".tmp");
        List<String> all = new java.util.ArrayList<>();
        all.add(header);
        all.addAll(body);
        Files.write(tmp, all, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
