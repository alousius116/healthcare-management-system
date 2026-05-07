/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;


/**
 *
 * @author ASUS
 */
import java.util.ArrayList;

public class HealthcareProgramData {
    public static ArrayList<Program> programList = new ArrayList<>();

    public static String getProgramNameById(String id) {
        if (id == null) return "Unknown Program";
        for (Program program : programList) {
            if (id.equalsIgnoreCase(program.getId())) {
                return program.getName();
            }
        }
        return "Unknown Program";
    }
}


