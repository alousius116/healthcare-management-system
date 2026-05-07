/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import javax.swing.*;
import java.awt.*;

/**
 *
 * @author ASUS
 */
public class UiUtil {
    private UiUtil() {}

    public static int getSelectedRowOrWarn(JTable table, Component parent) {
        int r = table.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(parent, "Please select a row first.", "No selection", JOptionPane.WARNING_MESSAGE);
        }
        return r;
    }
}
