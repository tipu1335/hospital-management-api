package com.tipu.hospital_api.repository;

import com.tipu.hospital_api.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}