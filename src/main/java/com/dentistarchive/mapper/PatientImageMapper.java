package com.dentistarchive.mapper;

import com.dentistarchive.dto.PatientImageDto;
import com.dentistarchive.entity.patient.PatientImage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PatientImageMapper implements EntityMapper<PatientImage, PatientImageDto>{

    public PatientImageDto toDto(PatientImage image) {

        PatientImageDto dto = new PatientImageDto();

        dto.setId(image.getId());
        dto.setCreatedAt(image.getCreatedAt());
        dto.setCreatedBy(image.getCreatedBy());
        dto.setUpdatedAt(image.getUpdatedAt());
        dto.setUpdatedBy(image.getUpdatedBy());
        dto.setArchivedAt(image.getArchivedAt());
        dto.setArchivedBy(image.getArchivedBy());
        dto.setArchived(image.isArchived());
        dto.setImageType(image.getImageType());
        dto.setOriginalFileName(image.getOriginalFileName());
        dto.setContentType(image.getContentType());
        dto.setTakenAt(image.getTakenAt());
        dto.setToothNumbers(image.getToothNumbers());
        dto.setNotes(image.getNotes());
        dto.setAppointmentId(image.getAppointmentId());
        dto.setPatientId(image.getPatientId());

        return dto;
    }
}





