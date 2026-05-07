/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 *
 * @author ASUS
 */
public class InventoryItem {
 private String id;
    private String name;
    private String category;
    private int quantity;
    private String expiryDate; // "YYYY-MM-DD" or "N/A"
    private double price;

    public InventoryItem(String id, String name, String category, int quantity, String expiryDate, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.price = price;
    }

    // --- getters & setters ---
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }
    public double getPrice() { return price; }

    public void setId(String v) { id = v; }
    public void setName(String v) { name = v; }
    public void setCategory(String v) { category = v; }
    public void setQuantity(int v) { quantity = v; }
    public void setExpiryDate(String v) { expiryDate = v; }
    public void setPrice(double v) { price = v; }

    // ✅ Computed getter (rounded to 2 d.p. to avoid tiny FP artifacts in UI)
    public double getTotalValue() {
        BigDecimal bd = BigDecimal.valueOf(quantity * price).setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public boolean isExpired() {
        if (expiryDate == null || expiryDate.trim().equalsIgnoreCase("N/A")) {
            return false;
        }
        try {
            LocalDate d = LocalDate.parse(expiryDate.trim());
            return d.isBefore(LocalDate.now());
        } catch (Exception ex) {
            return false; // if parse fails, treat as not expired
        }
    }

    /* ---------- TXT helpers (CSV-style rows in .txt file) ---------- */

    /** Row formatter for .txt files (comma-separated). */
    public String toTxtLine() {
        return toCsvLine(); // delegate: same format
    }

    /** Parser for .txt rows (comma-separated). */
    public static InventoryItem fromTxtLine(String line) {
        return fromCsvLine(line); // delegate: same format
    }

    /* ---------- CSV helpers (back-compat) ---------- */
    // Header order: id,name,category,quantity,expiry,price
    public String toCsvLine() {
        String[] cols = new String[] {
            id, name, category,
            Integer.toString(quantity),
            expiryDate == null ? "N/A" : expiryDate,
            Double.toString(price)
        };
        return csvJoin(cols);
    }

    public static InventoryItem fromCsvLine(String line) {
        String[] c = csvSplit(line, 6);
        String id = safe(c,0), name = safe(c,1), category = safe(c,2);
        int qty = 0; try { qty = Integer.parseInt(safe(c,3)); } catch (Exception ignored) {}
        String expiry = safe(c,4).isEmpty() ? "N/A" : safe(c,4);
        double price = 0.0; try { price = Double.parseDouble(safe(c,5)); } catch (Exception ignored) {}
        return new InventoryItem(id, name, category, qty, expiry, price);
    }

    private static String safe(String[] a, int i) { return (i < a.length && a[i] != null) ? a[i] : ""; }

    private static String csvJoin(String[] row) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < row.length; i++) {
            String v = row[i] == null ? "" : row[i];
            boolean needQuotes = v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r");
            if (needQuotes) v = "\"" + v.replace("\"", "\"\"") + "\"";
            sb.append(v);
            if (i < row.length - 1) sb.append(",");
        }
        return sb.toString();
    }

    private static String[] csvSplit(String line, int expected) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else { inQuotes = false; }
                } else cur.append(ch);
            } else {
                if (ch == '"') inQuotes = true;
                else if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        while (out.size() < expected) out.add("");
        return out.toArray(new String[0]);
    }

    // Optional: helpful for debugging/logs
    @Override public String toString() {
        return "InventoryItem{id='" + id + "', name='" + name + "', category='" + category +
               "', qty=" + quantity + ", expiry='" + expiryDate + "', price=" + price + "}";
    }
}
