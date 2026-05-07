/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.ArrayList;

/**
 *
 * @author ASUS
 */
public class HealthcareProgramData {
public static ArrayList<healthcareprogram> programList = new ArrayList<>();

    public static String getProgramNameById(String id) {
        for (healthcareprogram program : programList) {
            if (program.getId().equals(id)) {
                return program.getName();
            }
        }
        return "Unknown Program";
    }
}
