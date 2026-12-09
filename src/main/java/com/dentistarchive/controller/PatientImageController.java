package com.dentistarchive.controller;

import com.dentistarchive.dto.PatientImageDto;
import com.dentistarchive.dto.PatientImageUploadRequest;
import com.dentistarchive.dto.create.PatientImageCreateDto;
import com.dentistarchive.dto.update.PatientImageUpdateDto;
import com.dentistarchive.entity.patient.PatientImage;
import com.dentistarchive.mapper.PatientImageMapper;
import com.dentistarchive.search.filter.PatientImageFilter;
import com.dentistarchive.search.filter.SearchRequest;
import com.dentistarchive.search.filter.SearchResponse;
import com.dentistarchive.search.sort.PatientImageSort;
import com.dentistarchive.service.PatientImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@RestController
@Tag(name = "Image")
@RequestMapping("/api/v1/patient-image")
@PreAuthorize("hasRole('DOCTOR')")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PatientImageController extends BaseController {

    PatientImageService patientImageService;
    PatientImageMapper patientImageMapper;

    @GetMapping("/{id}")
    @Operation(summary = "Get patient image by id")
    public ResponseEntity<PatientImageDto> getImageById(@PathVariable UUID id) {
        return ResponseEntity.ok(patientImageMapper.toDto(patientImageService.getByIdOrElseThrow(id)));
    }

    @PostMapping("/search")
    @Operation(summary = "Search patient images")
    public SearchResponse<PatientImageDto> search(@RequestBody SearchRequest<PatientImageFilter, PatientImageSort> searchRequest) {
        return patientImageMapper.toSearchResponse(patientImageService.search(searchRequest));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create patient images")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = PatientImageUploadRequest.class),
                    encoding = {
                            @Encoding(
                                    name = "data",
                                    contentType = MediaType.APPLICATION_JSON_VALUE
                            ),
                            @Encoding(
                                    name = "file",
                                    contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE
                            )
                    }
            )
    )
    public ResponseEntity<PatientImageDto> create(
            @Valid @RequestPart("data") PatientImageCreateDto createDto,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(patientImageMapper.toDto(patientImageService.create(createDto, file)));
    }

    @GetMapping("/{id}/file")
    @Operation(summary = "Get patient image file")
    public ResponseEntity<InputStreamResource> getFile(@PathVariable UUID id) {

        PatientImage image = patientImageService.getAccessiblePatientImage(id);
        InputStream inputStream = patientImageService.download(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(image.getOriginalFileName())
                                .build()
                                .toString()
                )
                .body(new InputStreamResource(inputStream));
    }


    @PutMapping(value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Replace patient image file")
    public ResponseEntity<PatientImageDto> replaceFile(@PathVariable UUID id,
                                                       @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(patientImageMapper.toDto(patientImageService.replaceFile(id, file)));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update patient images info")
    public ResponseEntity<PatientImageDto> update(@PathVariable UUID id,
                                             @Valid @RequestBody PatientImageUpdateDto updateDto) {
        return ResponseEntity.ok(patientImageMapper.toDto(patientImageService.update(id, updateDto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (archive) patient images")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        patientImageService.archiveById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restore (unarchive) patient images")
    public ResponseEntity<PatientImageDto> unarchive(@PathVariable UUID id) {
        return ResponseEntity.ok(
                patientImageMapper.toDto(patientImageService.unarchiveById(id))
        );
    }

}
