package assignmentwork;


import assignmentwork.Appointment;
import java.util.List;
import java.util.Optional;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

/**
 *
 * @author ASUS
 */
public interface AppointmentStore {
    List<Appointment> findAll();
    Optional<Appointment> findById(String id);
    void add(Appointment a);
    void update(Appointment a);
}
