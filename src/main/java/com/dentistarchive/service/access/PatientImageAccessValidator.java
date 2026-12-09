package com.dentistarchive.service.access;

import com.dentistarchive.entity.patient.PatientImage;
import com.dentistarchive.repository.PatientRepository;
import com.dentistarchive.search.filter.PatientImageFilter;
import com.dentistarchive.security.AuthHolder;
import com.dentistarchive.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PatientImageAccessValidator extends BaseReadOnlyAccessValidator<PatientImage, PatientImageFilter> {
    final PatientRepository patientRepository;

    @Override
    protected PatientImageFilter buildAccessControlFilter() {
        CustomUserDetails details = AuthHolder.getUserDetailsOrElseThrow();

        return PatientImageFilter.builder()
                .doctorId(details.getUserId())
                .build();
    }

    @Override
    protected boolean hasAccess(PatientImage entity) {
        CustomUserDetails details = AuthHolder.getUserDetailsOrElseThrow();

        return patientRepository
                .getDoctorIdByPatientId(entity.getPatientId())
                .map(details.getUserId()::equals)
                .orElse(false);
   }

    @Override
    protected Class<PatientImageFilter> getFilterClass() {
        return PatientImageFilter.class;
    }
}
