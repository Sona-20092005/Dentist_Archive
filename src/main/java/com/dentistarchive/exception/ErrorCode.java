package com.dentistarchive.exception;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {

    SERVER_ERROR("server.error"),
    VALIDATION_ERROR("validation.error"),
    ENTITIES_NOT_FOUND("validation.entities-not-found"),
    ENTITY_NOT_FOUND("validation.entity-not-found"),
    IMPOSSIBLE_TO_PATCH_ARCHIVED_ENTITY("validation.impossible-to-patch-archived-entity"),
    FILE_MUST_NOT_BE_EMPTY("validation.file-must-not-be-empty"),
    USER_PASSWORD_IS_NOT_SECURE("validation.user.password.not-secure"),
    USER_PASSWORD_SAME_AS_OLD("validation.user.password.same-as-old"),
    LOGIN_DELAY_AFTER_FAILED_ATTEMPTS("validation.login-delay-after-failed-attempts"),
    USER_NOT_FOUND("validation.user-not-found"),
    AUTHORIZATION_BY_TEMPORARY_PASSWORD("validation.authorization.by-temporary-password"),
    REFRESH_TOKEN_INVALIDATED("validation.refresh-token-invalidated"),
    ACCESS_TOKEN_FORMAT_INVALID("access-token.format.invalid"),
    ACCESS_TOKEN_SIGNATURE_INVALID("access-token.signature.invalid"),
    ACCESS_TOKEN_EXPIRED("access-token.expired"),
    HTTP_REQUEST_PARSING_ERROR("validation.http.request.format.error"),
    ACCESS_DENIED("access.denied"),
    AUTHENTICATION_FAILED("authentication.failed"),
    INCORRECT_MEDIA_TYPE_ERROR("incorrect.content.type.error"),
    ENTITY_ALREADY_ARCHIVED("validation.entity.already-archived"),
    ENTITY_NOT_ARCHIVED("validation.entity.not-archived"),
    PATIENT_ALREADY_INACTIVE("validation.patient.already-inactive"),
    PATIENT_NOT_INACTIVE("validation.patient.not-inactive"),
    TOOTH_NUMBER_INVALID("validation.tooth-note.number.invalid"),
    TOOTH_NOTE_ALREADY_EXISTS("validation.tooth-note.already-exists"),
    WORK_SCHEDULE_PERIOD_INVALID("validation.work-schedule.period.invalid"),
    WORK_SCHEDULE_OVERLAP("validation.work-schedule.overlap"),
    WORK_SCHEDULE_RULE_TIME_RANGE_INVALID("validation.work-schedule.time-range.invalid"),
    WORK_SCHEDULE_RULE_OVERLAP("validation.work-schedule-rule.overlap"),
    WORK_SCHEDULE_MODIFICATION_TARGET_OVERLAP("validation.work-schedule-modification.target.overlap"),
    WORK_SCHEDULE_MODIFICATION_SOURCE_INVALID("validation.work-schedule-modification.source.invalid"),
    WORK_SCHEDULE_MODIFICATION_INPUT_INVALID("validation.work-schedule-modification.input.invalid"),
    WORK_SCHEDULE_MODIFICATION_SCHEDULE_CHANGE_NOT_ALLOWED("validation.work-schedule-modification.schedule-change-not-allowed"),
    NURSE_COMPENSATION_TYPE_CHANGE_ALREADY_EXISTS("validation.nurse.compensation-type-change.already-exists"),
    PATIENT_IMAGE_STORAGE_ERROR("storage.patient.image.error");

    String code;
}
