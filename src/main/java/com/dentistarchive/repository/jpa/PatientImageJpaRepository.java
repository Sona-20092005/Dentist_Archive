package com.dentistarchive.repository.jpa;

import com.dentistarchive.entity.patient.PatientImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;
import java.util.UUID;


public interface PatientImageJpaRepository
        extends JpaRepository<PatientImage, UUID>, QuerydslPredicateExecutor<PatientImage> {
    Optional<PatientImage> findByIdAndArchivedFalse(UUID id);
}
