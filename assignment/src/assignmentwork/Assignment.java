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

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("cwd = " + new java.io.File(".").getAbsolutePath());

                // Preload users from TXT so your screens have data
                assignmentwork.UserData.loadFromTxt();
                System.out.println("users loaded = " + assignmentwork.UserData.users.size());

                // Show login centered and on top (temp)
                loginscreen ui = new loginscreen();
                ui.setLocationRelativeTo(null);
                ui.setAlwaysOnTop(true);
                ui.setVisible(true);
            } catch (Throwable t) {
                t.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(null, "Startup error: " + t.getMessage());
            }
        });
    }
}
