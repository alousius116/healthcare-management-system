/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.IOException;
import java.util.*;

/**
 *
 * @author ASUS
 */

public class AppointmentDataAdapter implements AppointmentStore {

    @Override
    public List<Appointment> findAll() {
        return AppointmentData.getAllAppointments(); // assumes AppointmentData is already TXT-based
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return Optional.ofNullable(AppointmentData.findById(id));
    }

    @Override
    public void add(Appointment a) {
        try {
            AppointmentData.addAppointment(a); // persists to TXT inside
        } catch (IOException e) {
            throw new RuntimeException("Failed to save appointments.txt", e);
        }
    }

    @Override
    public void update(Appointment a) {
        try {
            AppointmentData.update(a); // persists to TXT inside
        } catch (IOException e) {
            throw new RuntimeException("Failed to update appointments.txt", e);
        }
    }
}
