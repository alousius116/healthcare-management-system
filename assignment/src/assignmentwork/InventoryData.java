/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;


/**
 *
 * @author ASUS
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class InventoryData {

    /** Live in-memory list (do not reassign). */
    public static final List<InventoryItem> items = new ArrayList<>();

    /** TXT with CSV-style rows. */
    private static final Path TXT_PATH = Paths.get("data/inventory.txt");
    private static final String HEADER  = "id,name,category,quantity,expiry,price";

    /* --------- Auto-load & seed on first use --------- */
    static {
        try {
            ensureFileWithHeader(TXT_PATH, HEADER);
            loadFromTxt();
            if (items.isEmpty()) {
                seedDefaults();
                saveToTxt();
            }
        } catch (IOException ignored) { /* keep app running even if first-run I/O fails */ }
    }

    private static void seedDefaults() {
        items.add(new InventoryItem("MED001","Paracetamol 500mg","Tablet",200,"2026-12-31",0.50));
        items.add(new InventoryItem("MED002","Amoxicillin 250mg","Capsule",120,"2026-06-30",1.20));
        items.add(new InventoryItem("CONS001","Surgical Mask","Consumable",1000,"2027-12-31",0.20));
        items.add(new InventoryItem("EQP001","Blood Pressure Monitor","Equipment",6,"2029-01-01",180.00));
    }

    /* --------- TXT I/O (CSV-style rows in a .txt file) --------- */

    /** Load inventory.txt into InventoryData.items (replaces in-memory list). */
    public static synchronized void loadFromTxt() throws IOException {
        ensureFileWithHeader(TXT_PATH, HEADER);
        items.clear();

        File f = TXT_PATH.toFile();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(f), StandardCharsets.UTF_8))) {

            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }     // skip header line
                if (line.trim().isEmpty()) continue;

                InventoryItem it = InventoryItem.fromTxtLine(line);
                if (it == null) continue;

                // avoid accidental duplicate IDs
                String id = it.getId();
                if (id != null && !id.trim().isEmpty()
                        && items.stream().noneMatch(x -> id.equalsIgnoreCase(x.getId()))) {
                    items.add(it);
                }
            }
        }
    }

    /** Save InventoryData.items to inventory.txt (overwrite). */
    public static synchronized void saveToTxt() throws IOException {
        ensureParentDir(TXT_PATH);
        File f = TXT_PATH.toFile();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(f, false), StandardCharsets.UTF_8))) {

            pw.println(HEADER);
            for (InventoryItem it : items) {
                pw.println(it.toTxtLine()); // comma-separated row
            }
        }
    }

    /* --------- Lookups & helpers --------- */

    /** Find item by ID (case-insensitive). */
    public static synchronized InventoryItem findById(String id) {
        if (id == null) return null;
        for (InventoryItem it : items) {
            if (it != null && it.getId() != null && it.getId().equalsIgnoreCase(id)) return it;
        }
        return null;
    }

    /** Return a copy of all items (to avoid external modification). */
    public static synchronized List<InventoryItem> getAllItems() {
        return new ArrayList<>(items);
    }

    /**
     * Lenient: increases/decreases stock; clamps at 0 if result negative.
     * Returns true if item found and updated.
     */
    public static synchronized boolean updateStock(String itemId, int delta) {
        InventoryItem it = findById(itemId);
        if (it == null) return false;
        int newQty = it.getQuantity() + delta;
        if (newQty < 0) newQty = 0;
        it.setQuantity(newQty);
        return true;
    }

    /**
     * Strict: increases/decreases stock; throws if result would be negative.
     * Returns true if item found and updated.
     */
    public static synchronized boolean updateStockStrict(String itemId, int delta) {
        InventoryItem it = findById(itemId);
        if (it == null) return false;
        int newQty = it.getQuantity() + delta;
        if (newQty < 0) throw new IllegalArgumentException("Resulting quantity would be negative");
        it.setQuantity(newQty);
        return true;
    }

    /**
     * Find by product name, with forgiving normalization (case-insensitive,
     * ignores spaces/symbols so "Paracetamol 500 mg" == "Paracetamol 500mg").
     */
    public static synchronized InventoryItem findByName(String name) {
        if (name == null) return null;
        String key = norm(name);

        // exact normalized match first
        for (InventoryItem it : items) {
            if (it == null || it.getName() == null) continue;
            if (norm(it.getName()).equals(key)) return it;
        }
        // then "contains" normalized (useful for minor differences)
        for (InventoryItem it : items) {
            if (it == null || it.getName() == null) continue;
            if (norm(it.getName()).contains(key) || key.contains(norm(it.getName()))) return it;
        }
        return null;
    }

    /** Normalize for name comparison. */
    private static String norm(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    /* --------- File helpers --------- */

    private static void ensureFileWithHeader(Path file, String header) throws IOException {
        ensureParentDir(file);
        if (!Files.exists(file)) {
            try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                bw.write(header);
                bw.write("\n");
            }
        } else if (Files.size(file) == 0L) {
            try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                bw.write(header);
                bw.write("\n");
            }
        }
    }

    private static void ensureParentDir(Path file) throws IOException {
        Path parent = file.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
    }
}
