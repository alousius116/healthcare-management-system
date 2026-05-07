/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public interface TxtSerializable {
    /** @return ONE comma-separated TXT row (WITHOUT header). */
    String toTxt();

    // ---------- TXT helpers (static) ----------

    /** Join fields into a comma-separated row with proper quoting/escaping. */
    static String join(String... fields) {
        if (fields == null || fields.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    /** Escape a single field for comma-separated TXT (quote if needed, double internal quotes). */
    static String escape(String field) {
        if (field == null) field = "";
        boolean needsQuote = field.indexOf(',')>=0 || field.indexOf('"')>=0 || field.indexOf('\n')>=0 || field.indexOf('\r')>=0;
        if (!needsQuote) return field;
        return "\"" + field.replace("\"", "\"\"") + "\"";
    }

    /** Parse a row into fields, handling quotes and doubled quotes. */
    static String[] split(String line) {
        if (line == null) return new String[]{""};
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
    // in TxtSerializable
static String[] parse(String line) {
    return split(line);
}

}
