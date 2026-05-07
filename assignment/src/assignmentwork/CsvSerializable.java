/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public interface CsvSerializable {
    /**
 * Contract for models that can be serialized into a single CSV line (no header).
 * Includes tiny CSV helpers so your models stay concise.
 *
 * Example usage in a model:
 *   public class Medicine implements CsvSerializable {
 *       @Override public String toCsv() {
 *           return CsvSerializable.join(id, name, category,
 *                   String.valueOf(quantity), expiry, String.valueOf(price));
 *       }
 *       public static Medicine fromCsv(String line) {
 *           String[] a = CsvSerializable.parse(line);
 *           // adapt indexes to your CSV header
 *           return new Medicine(a[0], a[1], a[2],
 *                   Integer.parseInt(a[3]), a[4], Double.parseDouble(a[5]));
 *       }
 *   }
 */


    /** @return ONE CSV line (WITHOUT header). */
    String toCsv();

    // ---------- CSV helpers (static) ----------

    /** Join fields into a CSV line with proper escaping. */
    static String join(String... fields) {
        if (fields == null || fields.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    /** Escape a single field for CSV. */
    static String escape(String field) {
        if (field == null) field = "";
        boolean needsQuote = false;
        for (int i = 0; i < field.length(); i++) {
            char c = field.charAt(i);
            if (c == ',' || c == '"' || c == '\n' || c == '\r') { needsQuote = true; break; }
        }
        if (!needsQuote) return field;
        return "\"" + field.replace("\"", "\"\"") + "\"";
    }

    /** Parse a CSV line into fields, handling quotes and doubled quotes. */
    static String[] parse(String line) {
        if (line == null || line.isEmpty()) return new String[]{""};
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQuotes = false;
                } else cur.append(ch);
            } else {
                if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else if (ch == '"') { inQuotes = true; }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

}
