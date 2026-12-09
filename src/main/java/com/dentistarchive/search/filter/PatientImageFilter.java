package com.dentistarchive.search.filter;

import com.dentistarchive.enums.PatientImageType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientImageFilter extends ArchivingBaseFilter<PatientImageFilter>{

    RangeFilter<OffsetDateTime> createdAt;

    Set<PatientImageType> types;

    Integer toothNumber;

    UUID appointmentId;

    UUID patientId;

    UUID doctorId;
}
