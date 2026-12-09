package com.dentistarchive.entity.patient;

import com.dentistarchive.entity.ArchivableBaseEntity;
import com.dentistarchive.enums.PatientImageType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientImage extends ArchivableBaseEntity {

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "image_type", nullable = false)
    PatientImageType imageType;

    @NotBlank
    @Column(name = "storage_key", nullable = false)
    String storageKey;

    @Column(name = "original_file_name")
    String originalFileName;

    @Column(name = "content_type")
    String contentType;

    String notes;

    @Column(name = "taken_at")
    OffsetDateTime takenAt;

    @Type(JsonType.class)
    @Column(name = "tooth_numbers", columnDefinition = "jsonb")
    List<@NotNull Integer> toothNumbers;

    @Column(name = "appointment_id")
    UUID appointmentId;

    @NotNull
    @Column(name = "patient_id", nullable = false)
    UUID patientId;
}


