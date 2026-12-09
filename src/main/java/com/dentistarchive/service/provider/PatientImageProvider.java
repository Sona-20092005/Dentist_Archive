package com.dentistarchive.service.provider;

import com.dentistarchive.dto.create.PatientImageCreateDto;
import com.dentistarchive.dto.update.PatientImageUpdateDto;
import com.dentistarchive.entity.patient.PatientImage;
import org.springframework.stereotype.Component;


@Component
public class PatientImageProvider {

    public PatientImage create(PatientImageCreateDto createDto) {

        PatientImage image = new PatientImage();
        image.setImageType(createDto.getImageType());
        image.setTakenAt(createDto.getTakenAt());
        image.setToothNumbers(createDto.getToothNumbers());
        image.setAppointmentId(createDto.getAppointmentId());
        image.setNotes(createDto.getNotes());
        image.setPatientId(createDto.getPatientId());

        return image;
    }


    public PatientImage update(PatientImage image, PatientImageUpdateDto updateDto) {

        image.setImageType(updateDto.getImageType());
        image.setTakenAt(updateDto.getTakenAt());
        image.setToothNumbers(updateDto.getToothNumbers());
        image.setAppointmentId(updateDto.getAppointmentId());
        image.setNotes(updateDto.getNotes());

        return image;
    }
}
