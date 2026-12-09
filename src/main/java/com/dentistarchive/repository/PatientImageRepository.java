package com.dentistarchive.repository;

import com.dentistarchive.entity.patient.PatientImage;
import com.dentistarchive.repository.jpa.PatientImageJpaRepository;
import com.dentistarchive.repository.search.PatientImageSearchMapper;
import com.dentistarchive.search.filter.PatientImageFilter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PatientImageRepository extends BaseReadOnlyRepository<PatientImage, PatientImageFilter> {

    PatientImageJpaRepository jpaRepository;

    public PatientImageRepository(
            PatientImageSearchMapper searchMapper,
            PatientImageJpaRepository jpaRepository
    ) {
        super(searchMapper, jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Transactional(readOnly = true)
    public Optional<PatientImage> getByIdAndNotArchived(UUID id) {
        return jpaRepository.findByIdAndArchivedFalse(id);
    }

    @Transactional
    public PatientImage save(PatientImage plan) {
        return jpaRepository.save(plan);
    }

    @Transactional
    public void deleteAll() {
        jpaRepository.deleteAll();
    }
}
