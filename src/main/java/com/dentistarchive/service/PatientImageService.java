package com.dentistarchive.service;

import com.dentistarchive.dto.create.PatientImageCreateDto;
import com.dentistarchive.dto.update.PatientImageUpdateDto;
import com.dentistarchive.entity.patient.Patient;
import com.dentistarchive.entity.patient.PatientImage;
import com.dentistarchive.entity.schedule.Appointment;
import com.dentistarchive.exception.EntityNotFoundByIdException;
import com.dentistarchive.exception.PatientImageStorageException;
import com.dentistarchive.repository.PatientImageRepository;
import com.dentistarchive.search.filter.PatientImageFilter;
import com.dentistarchive.service.access.PatientImageAccessValidator;
import com.dentistarchive.service.provider.PatientImageProvider;
import com.dentistarchive.service.storage.PatientImageStorageService;
import com.dentistarchive.utils.UUIDGenerator;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;

@Service
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PatientImageService extends BaseReadOnlyService<PatientImage, PatientImageFilter>
        implements ArchivableService<PatientImage, PatientImageFilter> {
    PatientService patientService;
    PatientImageRepository patientImageRepository;
    PatientImageAccessValidator accessValidator;
    PatientImageProvider patientImageProvider;
    AppointmentService appointmentService;
    PatientImageStorageService storageService;

    public PatientImageService(
            PatientService patientService,
            PatientImageRepository patientImageRepository,
            PatientImageAccessValidator accessValidator,
            PatientImageProvider patientImageProvider,
            AppointmentService appointmentService,
            PatientImageStorageService storageService
    ) {
        super(
                PatientImage.class,
                PatientImageFilter.class,
                patientImageRepository,
                accessValidator
        );
        this.patientService = patientService;
        this.patientImageRepository = patientImageRepository;
        this.accessValidator = accessValidator;
        this.patientImageProvider = patientImageProvider;
        this.appointmentService = appointmentService;
        this.storageService = storageService;
    }

    @Transactional
    public PatientImage create(@Valid PatientImageCreateDto createDto, MultipartFile file) {
        Patient patient = patientService.getAccessiblePatient(createDto.getPatientId());

        Appointment appointment = appointmentService.getAccessibleAppointment(createDto.getAppointmentId());

        validateAppointmentPatient(appointment, patient);
        validateFile(file);

        PatientImage image = patientImageProvider.create(createDto);
        image.setId(UUIDGenerator.generateUUIDv7());

        String storageKey = buildStorageKey(patient, image.getId(), file.getOriginalFilename());
        setFileInformation(image, file, storageKey);

        uploadFile(storageKey, file);

        try {
            PatientImage savedImage = save(image);
            registerDeleteOnRollback(storageKey);

            return savedImage;
        }
        catch (RuntimeException e) {
            deleteStorageObject(storageKey, e);
            throw e;
        }
    }

    @Transactional(propagation = Propagation.NEVER)
    public PatientImage update(UUID id, @Valid PatientImageUpdateDto updateDto) {
        PatientImage image = getAccessiblePatientImage(id);

        Appointment appointment = appointmentService.getAccessibleAppointment(
                updateDto.getAppointmentId()
        );

        validateAppointmentPatient(appointment, patientService.getAccessiblePatient(image.getPatientId()));

        patientImageProvider.update(image, updateDto);

        return patientImageRepository.save(image);
    }

    @Transactional
    public PatientImage replaceFile(UUID id, MultipartFile file) {
        validateFile(file);

        PatientImage image = getAccessiblePatientImage(id);
        Patient patient = patientService.getAccessiblePatient(image.getPatientId());

        String oldStorageKey = image.getStorageKey();
        String newStorageKey = buildStorageKey(
                patient,
                image.getId(),
                file.getOriginalFilename()
        );

        uploadFile(newStorageKey, file);

        try {
            setFileInformation(image, file, newStorageKey);

            PatientImage savedImage = patientImageRepository.save(image);
            registerReplacementSynchronization(oldStorageKey, newStorageKey);

            return savedImage;

        } catch (RuntimeException e) {
            deleteStorageObject(newStorageKey, e);
            throw e;
        }
    }

    @Override
    public PatientImage save(PatientImage entity) {
        return patientImageRepository.save(entity);
    }

    @Override
    public void afterArchive(PatientImage entity) {}

    @Override
    public void afterUnarchive(PatientImage entity) {}

    public PatientImage getAccessiblePatientImage(UUID id) {
        if (id == null) {
            return null;
        }

        PatientImage patientImage = patientImageRepository
                .getByIdAndNotArchived(id)
                .orElseThrow(() ->
                        new EntityNotFoundByIdException(PatientImage.class, id));

        accessValidator.validateAccess(patientImage);

        return patientImage;
    }

    private void registerDeleteOnRollback(String storageKey) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status != TransactionSynchronization.STATUS_COMMITTED) {
                            deleteStorageObject(storageKey);
                        }
                    }
                }
        );
    }

    private void registerReplacementSynchronization(String oldStorageKey, String newStorageKey) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == TransactionSynchronization.STATUS_COMMITTED) {
                            deleteStorageObject(oldStorageKey);
                        } else {
                            deleteStorageObject(newStorageKey);
                        }
                    }
                }
        );
    }

    private void deleteStorageObject(String storageKey) {
        try {
            storageService.delete(storageKey);
        } catch (PatientImageStorageException e) {
//            log.error("Failed to delete patient image from storage: {}", storageKey, e);
            throw e;
        }
    }

    private void deleteStorageObject(String storageKey, RuntimeException originalException) {
        try {
            storageService.delete(storageKey);
        } catch (PatientImageStorageException e) {
            originalException.addSuppressed(e);
        }
    }

    public InputStream download(UUID imageId) {
        PatientImage image = getAccessiblePatientImage(imageId);

        return storageService.download(image.getStorageKey());
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }

        return fileName.substring(fileName.lastIndexOf(".")).toLowerCase(Locale.ROOT);
    }

    private void validateAppointmentPatient(Appointment appointment, Patient patient) {
        if (appointment != null && !appointment.getPatientId().equals(patient.getId())) {
            throw new IllegalArgumentException("Appointment does not belong to the specified patient");
        }
    }

    private String buildStorageKey(Patient patient, UUID imageId, String fileName) {
        return ""
                + patient.getDoctorId() + "/"
                + patient.getId() + "/"
                + imageId
                + getFileExtension(fileName);
    }

    private void uploadFile(String storageKey, MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            storageService.upload(
                    storageKey,
                    inputStream,
                    file.getSize(),
                    file.getContentType()
            );
        } catch (IOException e) {
            throw new PatientImageStorageException(e);
        }
    }

    private void setFileInformation(PatientImage image, MultipartFile file, String storageKey) {
        image.setStorageKey(storageKey);
        image.setOriginalFileName(file.getOriginalFilename());
        image.setContentType(file.getContentType());
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file cannot be empty");
        }
    }
}
