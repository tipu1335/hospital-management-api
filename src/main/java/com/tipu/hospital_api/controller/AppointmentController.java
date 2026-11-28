package com.tipu.hospital_api.controller;

import com.tipu.hospital_api.dto.BookingRequest;
import com.tipu.hospital_api.exception.DoctorNotAvailableException;
import com.tipu.hospital_api.exception.InvalidAppointmentStateException;
import com.tipu.hospital_api.exception.ResourceNotFoundException;
import com.tipu.hospital_api.model.Appointment;
import com.tipu.hospital_api.model.AppointmentStatus;
import com.tipu.hospital_api.model.Doctor;
import com.tipu.hospital_api.model.Patient;
import com.tipu.hospital_api.repository.AppointmentRepository;
import com.tipu.hospital_api.repository.DoctorRepository;
import com.tipu.hospital_api.repository.PatientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentController(AppointmentRepository appointmentRepository,
                                 DoctorRepository doctorRepository,
                                 PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Appointment book(@Valid @RequestBody BookingRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient with ID " + request.patientId() + " not found"));
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor with ID " + request.doctorId() + " not found"));

        if (!doctor.getAvailableSlots().contains(request.slot())) {
            throw new DoctorNotAvailableException(
                    "Dr. " + doctor.getName() + " is not available at " + request.slot());
        }

        doctor.getAvailableSlots().remove(request.slot());
        doctorRepository.save(doctor);

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setSlot(request.slot());
        return appointmentRepository.save(appointment);
    }

    @GetMapping
    public List<Appointment> getAll() {
        return appointmentRepository.findAll();
    }

    @GetMapping("/patient/{patientId}")
    public List<Appointment> getByPatient(@PathVariable Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @PutMapping("/{id}/cancel")
    @Transactional
    public Appointment cancel(@PathVariable Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment with ID " + id + " not found"));

        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new InvalidAppointmentStateException("Only scheduled appointments can be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Doctor doctor = appointment.getDoctor();
        doctor.getAvailableSlots().add(appointment.getSlot());
        doctorRepository.save(doctor);
        return appointmentRepository.save(appointment);
    }
}