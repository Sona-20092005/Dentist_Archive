package com.dentistarchive.repository.search;

import com.dentistarchive.search.PredicateBuilder;
import com.dentistarchive.search.SearchMapper;
import com.dentistarchive.search.SortBuilder;
import com.dentistarchive.search.filter.PatientImageFilter;
import com.dentistarchive.search.sort.PatientImageSort;
import com.dentistarchive.search.sort.SortDirection;
import com.querydsl.core.types.Predicate;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import static com.dentistarchive.entity.patient.QPatient.patient;
import static com.dentistarchive.entity.patient.QPatientImage.patientImage;
import static com.querydsl.jpa.JPAExpressions.select;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PatientImageSearchMapper extends SearchMapper<PatientImageFilter, PatientImageSort> {

    @Override
    protected Predicate toPredicateExceptSubFilters(PatientImageFilter filter) {
        PredicateBuilder builder = PredicateBuilder.builder(PredicateBuilder.Aggregation.AND)
                .in(patientImage.id, filter.getIds())
                .eq(patientImage.archived, filter.getArchived())
                .eq(patientImage.appointmentId, filter.getAppointmentId())
                .eq(patientImage.patientId, filter.getPatientId())
                .in(patientImage.imageType, filter.getTypes())
                .inRange(patientImage.createdAt, filter.getCreatedAt());

        if (filter.getToothNumber() != null) {
            builder.jsonbContainsIgnoreCase(
                    patientImage.toothNumbers,
                    filter.getToothNumber().toString()
            );
        }

        if (filter.getDoctorId() != null) {
            builder.and(
                    patientImage.patientId.in(
                            select(patient.id)
                                    .from(patient)
                                    .where(patient.doctorId.eq(filter.getDoctorId()))
                    )
            );
        }

        return builder.build();
    }

    @Override
    protected Sort.Order toOrder(PatientImageSort sortName, SortDirection direction) {
        return switch (sortName) {
            case TAKEN_AT -> SortBuilder.buildOrder(patientImage.takenAt, direction);
            case CREATED_AT -> SortBuilder.buildOrder(patientImage.createdAt, direction);
            case UPDATED_AT -> SortBuilder.buildOrder(patientImage.updatedAt, direction);
        };
    }

    @Override
    protected Class<PatientImageFilter> getFilterClass() {
        return PatientImageFilter.class;
    }

}
