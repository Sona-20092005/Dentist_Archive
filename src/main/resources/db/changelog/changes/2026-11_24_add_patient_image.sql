create table patient_image
(
    id                uuid primary key,
    created_at        timestamptz not null,
    created_by        uuid,
    updated_at        timestamptz,
    updated_by        uuid,
    archived          boolean     not null,
    archived_at       timestamptz,
    archived_by       uuid,

    image_type         varchar(255) not null,
    storage_key        varchar(255) not null,
    original_file_name varchar(255),
    content_type       varchar(255),
    notes              text,
    taken_at           timestamptz,
    tooth_numbers      jsonb,
    appointment_id     uuid,
    patient_id         uuid not null,

    constraint fk_patient_image_patient
        foreign key (patient_id) references patient (id),

    constraint fk_patient_image_appointment
        foreign key (appointment_id) references appointment (id)
);