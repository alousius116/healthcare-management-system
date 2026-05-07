/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class Assignment {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
   javax.swing.SwingUtilities.invokeLater(() -> {
        try {
            System.out.println("cwd = " + new java.io.File(".").getAbsolutePath());
 
            // preload to see counts in Output
            assignmentwork.UserData.loadFromCsv();
            System.out.println("users loaded = " + assignmentwork.UserData.users.size());
 
            // show login centered (and bring to front so you can’t miss it)
            loginscreen ui = new loginscreen();
            ui.setLocationRelativeTo(null);
            ui.setAlwaysOnTop(true); // TEMP; remove later if you want
            ui.setVisible(true);
        } catch (Throwable t) {
            t.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Startup error: " + t.getMessage());
        }
    });
    } // TODO code application logic here
    }
    
