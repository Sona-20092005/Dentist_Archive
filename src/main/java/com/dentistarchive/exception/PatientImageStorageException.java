package com.dentistarchive.exception;


import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PatientImageStorageException extends CommonErrorCodeException {

    private final String message;

    public PatientImageStorageException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }

    public PatientImageStorageException(Throwable cause) {
        super("Failed to store patient image", cause);
        this.message = "Failed to store patient image";
    }

    @Override
    public String getErrorCode() {
        return ErrorCode.PATIENT_IMAGE_STORAGE_ERROR.getCode();
    }

    @Override
    public String getMessage() {
        return String.format(message, getCause());
    }

}
