package com.dentistarchive.dto.create;

import com.dentistarchive.dto.PatientImageDto;
import com.dentistarchive.enums.PatientImageType;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@FieldNameConstants
public class PatientImageCreateDto extends BaseCreateDto<PatientImageDto>{

    @NotNull
    PatientImageType imageType;

    String notes;

    OffsetDateTime takenAt;

    List<@NotNull Integer> toothNumbers;

    UUID appointmentId;

    @NotNull
    UUID patientId;
}
