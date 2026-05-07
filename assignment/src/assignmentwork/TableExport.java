/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import javax.swing.*;
import java.io.*;
import javax.swing.table.TableModel;
import java.nio.charset.StandardCharsets;

/** Exports any JTable to a text file (comma-separated inside .txt). */
public class TableExport {
    private TableExport() {}

    public static void export(JTable table, String defaultFileName) {
        if (table == null || table.getModel() == null) {
            JOptionPane.showMessageDialog(null, "Nothing to export."); return;
        }

        // Ensure .txt default
        String def = defaultFileName == null || defaultFileName.trim().isEmpty()
                ? "export.txt" : defaultFileName.trim();
        if (!def.toLowerCase().endsWith(".txt")) def = def + ".txt";

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(def));
        if (fc.showSaveDialog(table) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        // If user omitted extension, enforce .txt
        if (!f.getName().toLowerCase().endsWith(".txt")) {
            f = new File(f.getParentFile(), f.getName() + ".txt");
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {

            TableModel m = table.getModel();

            // header
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0) bw.write(',');
                bw.write(esc(String.valueOf(m.getColumnName(c))));
            }
            bw.write("\n");

            // rows
            for (int r = 0; r < m.getRowCount(); r++) {
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0) bw.write(',');
                    Object val = m.getValueAt(r, c);
                    bw.write(esc(val == null ? "" : String.valueOf(val)));
                }
                bw.write("\n");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(table, "Export failed:\n" + ex.getMessage(),
                    "I/O Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(table, "Exported successfully:\n" + f.getAbsolutePath());
    }

    private static String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}
