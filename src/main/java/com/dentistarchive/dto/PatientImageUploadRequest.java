package com.dentistarchive.dto;

import com.dentistarchive.dto.create.PatientImageCreateDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class PatientImageUploadRequest {

    @Schema(implementation = PatientImageCreateDto.class)
    private PatientImageCreateDto data;

    @Schema(type = "string", format = "binary")
    private MultipartFile file;
}