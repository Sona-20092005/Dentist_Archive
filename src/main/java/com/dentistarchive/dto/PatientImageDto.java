package com.dentistarchive.dto;

import com.dentistarchive.enums.PatientImageType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PROTECTED)
public class PatientImageDto extends ArchivingBaseDto {

    PatientImageType imageType;

    String originalFileName;

    String contentType;

    String notes;

    OffsetDateTime takenAt;

    List<Integer> toothNumbers;

    UUID appointmentId;

    UUID patientId;
}
