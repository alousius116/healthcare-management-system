/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author ASUS
 */
public class TableExport {
    private TableExport() {}

    public static void export(JTable table, String defaultFileName) {
        if (table == null || table.getModel() == null) {
            JOptionPane.showMessageDialog(null, "Nothing to export."); return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultFileName));
        if (fc.showSaveDialog(table) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(f), StandardCharsets.UTF_8))) {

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
